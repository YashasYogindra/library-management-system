import java.util.Queue;

public interface Borrowable {
    int getFinePerDay();

    boolean isOnLoan();

    Member getBorrower();

    int getDueDay();

    void lend(Member member, int dueDay);

    void takeBack();

    Queue<Member> getWaitList();
}
