import java.util.Queue;

public interface Borrowable {
    int getFinePerDay();

    Member getBorrower();

    int getDueDay();

    Queue<Member> getWaitList();
}
