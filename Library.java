import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;

public class Library {
    private final TreeMap<String, LibraryItem> items = new TreeMap<>();
    private final HashMap<String, Member> members = new HashMap<>();
    private int today;

    public void addItem(LibraryItem item) {
        items.put(item.getId(), item);
    }

    public void addMember(Member member) {
        members.put(member.getId(), member);
    }

    public int borrow(String memberId, String itemId) throws LibraryException {
        Member member = getMember(memberId);
        Borrowable item = getBorrowable(itemId);
        if (item.isOnLoan()) {
            throw new ItemNotAvailableException(itemId + " is on loan");
        }
        if (member.isFull()) {
            throw new BorrowLimitExceededException(memberId + " has reached the limit of " + member.getMaxItems());
        }
        return issue(item, member);
    }

    public String returnItem(String itemId) throws LibraryException {
        Borrowable item = getBorrowable(itemId);
        if (!item.isOnLoan()) {
            throw new ItemNotOnLoanException(itemId + " is not on loan");
        }
        int fine = daysLate(item) * item.getFinePerDay();
        item.getBorrower().removeItem(item);
        item.takeBack();
        Member next = nextWaiting(item);
        if (next == null) {
            return "fine " + fine;
        }
        int dueDay = issue(item, next);
        return "fine " + fine + ", issued to " + next.getId() + " due on day " + dueDay;
    }

    public void reserve(String memberId, String itemId) throws LibraryException {
        Member member = getMember(memberId);
        Borrowable item = getBorrowable(itemId);
        if (!item.isOnLoan()) {
            throw new ReservationNotAllowedException(itemId + " is available");
        }
        if (item.getBorrower() == member) {
            throw new ReservationNotAllowedException(memberId + " already has " + itemId);
        }
        if (item.getWaitList().contains(member)) {
            throw new ReservationNotAllowedException(memberId + " already reserved " + itemId);
        }
        item.getWaitList().add(member);
    }

    public int advance(int days) {
        today = today + days;
        return today;
    }

    public List<String> search(String text) {
        List<LibraryItem> matches = new ArrayList<>();
        for (LibraryItem item : items.values()) {
            if (item.getTitle().toLowerCase().contains(text.toLowerCase())) {
                matches.add(item);
            }
        }
        matches.sort(Comparator.comparing(LibraryItem::getTitle).thenComparing(LibraryItem::getId));
        List<String> lines = new ArrayList<>();
        for (LibraryItem item : matches) {
            lines.add(item.getId() + "|" + item.getType() + "|" + item.getTitle());
        }
        return lines;
    }

    public List<String> loans(String memberId) throws LibraryException {
        Member member = getMember(memberId);
        List<Borrowable> loans = new ArrayList<>(member.getBorrowed());
        loans.sort(Comparator.comparingInt(Borrowable::getDueDay)
                .thenComparing(item -> asItem(item).getId()));
        List<String> lines = new ArrayList<>();
        for (Borrowable item : loans) {
            lines.add(asItem(item).getId() + "|" + asItem(item).getTitle() + "|" + item.getDueDay());
        }
        return lines;
    }

    public List<String> overdue() {
        List<Borrowable> late = new ArrayList<>();
        for (LibraryItem item : items.values()) {
            if (item instanceof Borrowable && daysLate((Borrowable) item) > 0) {
                late.add((Borrowable) item);
            }
        }
        late.sort(Comparator.comparingInt(this::daysLate).reversed()
                .thenComparing(item -> asItem(item).getId()));
        List<String> lines = new ArrayList<>();
        for (Borrowable item : late) {
            int fine = daysLate(item) * item.getFinePerDay();
            lines.add(asItem(item).getId() + "|" + item.getBorrower().getId() + "|"
                    + daysLate(item) + "|" + fine);
        }
        return lines;
    }

    public List<String> inventory() {
        List<String> lines = new ArrayList<>();
        for (LibraryItem item : items.values()) {
            lines.add(item.getId() + "|" + item.getType() + "|" + item.getStatus());
        }
        return lines;
    }

    private LibraryItem getItem(String id) throws ItemNotFoundException {
        LibraryItem item = items.get(id);
        if (item == null) {
            throw new ItemNotFoundException("item " + id + " not found");
        }
        return item;
    }

    private Member getMember(String id) throws MemberNotFoundException {
        Member member = members.get(id);
        if (member == null) {
            throw new MemberNotFoundException("member " + id + " not found");
        }
        return member;
    }

    private Borrowable getBorrowable(String id) throws LibraryException {
        LibraryItem item = getItem(id);
        if (!(item instanceof Borrowable)) {
            throw new ItemNotAvailableException(id + " cannot be borrowed");
        }
        return (Borrowable) item;
    }

    private int daysLate(Borrowable item) {
        if (item.isOnLoan() && today > item.getDueDay()) {
            return today - item.getDueDay();
        }
        return 0;
    }

    private LibraryItem asItem(Borrowable item) {
        return (LibraryItem) item;
    }

    private int issue(Borrowable item, Member member) {
        int dueDay = today + member.getLoanPeriod();
        item.lend(member, dueDay);
        member.addItem(item);
        item.getWaitList().remove(member);
        return dueDay;
    }

    private Member nextWaiting(Borrowable item) {
        for (Member member : item.getWaitList()) {
            if (!member.isFull()) {
                return member;
            }
        }
        return null;
    }
}
