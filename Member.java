import java.util.ArrayList;
import java.util.List;

public abstract class Member {
    private final String id;
    private final String name;
    private final List<Borrowable> borrowed = new ArrayList<>();

    public Member(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Borrowable> getBorrowed() {
        return borrowed;
    }

    public abstract int getMaxItems();

    public abstract int getLoanPeriod();
}
