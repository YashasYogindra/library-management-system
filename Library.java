import java.util.ArrayList;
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

    public String borrow(String memberId, String itemId) {
        Member member = getMember(memberId);
        if (member == null) {
            return "ERROR member " + memberId + " not found";
        }
        if (getItem(itemId) == null) {
            return "ERROR item " + itemId + " not found";
        }
        Borrowable item = getBorrowable(itemId);
        if (item == null) {
            return "ERROR " + itemId + " cannot be borrowed";
        }
        if (item.isOnLoan()) {
            return "ERROR " + itemId + " is on loan";
        }
        if (member.isFull()) {
            return "ERROR " + memberId + " has reached the limit of " + member.getMaxItems();
        }
        int dueDay = today + member.getLoanPeriod();
        item.lend(member, dueDay);
        member.addItem(item);
        return "OK due on day " + dueDay;
    }

    public String returnItem(String itemId) {
        if (getItem(itemId) == null) {
            return "ERROR item " + itemId + " not found";
        }
        Borrowable item = getBorrowable(itemId);
        if (item == null) {
            return "ERROR " + itemId + " cannot be borrowed";
        }
        if (!item.isOnLoan()) {
            return "ERROR " + itemId + " is not on loan";
        }
        int fine = daysLate(item) * item.getFinePerDay();
        item.getBorrower().removeItem(item);
        item.takeBack();
        return "OK fine " + fine;
    }

    public int advance(int days) {
        today = today + days;
        return today;
    }

    public List<String> inventory() {
        List<String> lines = new ArrayList<>();
        for (LibraryItem item : items.values()) {
            lines.add(item.getId() + "|" + item.getType() + "|" + item.getStatus());
        }
        return lines;
    }

    private LibraryItem getItem(String id) {
        return items.get(id);
    }

    private Member getMember(String id) {
        return members.get(id);
    }

    private Borrowable getBorrowable(String id) {
        LibraryItem item = getItem(id);
        if (item instanceof Borrowable) {
            return (Borrowable) item;
        }
        return null;
    }

    private int daysLate(Borrowable item) {
        if (today > item.getDueDay()) {
            return today - item.getDueDay();
        }
        return 0;
    }
}
