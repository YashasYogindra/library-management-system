import java.util.LinkedList;
import java.util.Queue;

public class Magazine extends LibraryItem implements Borrowable {
    private final String issue;
    private Member borrower;
    private int dueDay;
    private final Queue<Member> waitList = new LinkedList<>();

    public Magazine(String id, String title, String issue) {
        super(id, title);
        this.issue = issue;
    }

    public String getIssue() {
        return issue;
    }

    @Override
    public String getType() {
        return "MAGAZINE";
    }

    @Override
    public String getStatus() {
        return isOnLoan() ? "ON_LOAN|" + borrower.getId() : "AVAILABLE";
    }

    @Override
    public int getFinePerDay() {
        return 1;
    }

    @Override
    public boolean isOnLoan() {
        return borrower != null;
    }

    @Override
    public Member getBorrower() {
        return borrower;
    }

    @Override
    public int getDueDay() {
        return dueDay;
    }

    @Override
    public void lend(Member member, int dueDay) {
        this.borrower = member;
        this.dueDay = dueDay;
    }

    @Override
    public void takeBack() {
        this.borrower = null;
        this.dueDay = 0;
    }

    @Override
    public Queue<Member> getWaitList() {
        return waitList;
    }
}
