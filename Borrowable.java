import java.util.Queue;

public interface Borrowable {
    int getFinePerDay();

    boolean isOnLoan();

    Member getBorrower();

    int getDueDay();

    Queue<Member> getWaitList();
}
