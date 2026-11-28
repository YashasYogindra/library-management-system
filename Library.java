import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Library {
    private final TreeMap<String, LibraryItem> items = new TreeMap<>();
    private final Map<String, Member> members = new HashMap<>();

    public void addItem(LibraryItem item) {
        items.put(item.getId(), item);
    }

    public void addMember(Member member) {
        members.put(member.getId(), member);
    }

    public List<String> inventory() {
        List<String> lines = new ArrayList<>();
        for (LibraryItem item : items.values()) {
            lines.add(item.getId() + "|" + item.getType() + "|" + item.getStatus());
        }
        return lines;
    }

}
