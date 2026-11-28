import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();
        Scanner in = new Scanner(System.in);

        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split("\\|", -1);
            switch (p[0]) {
                case "ADD_BOOK":
                    library.addItem(new Book(p[1], p[2], p[3]));
                    System.out.println("OK");
                    break;
                case "ADD_MAGAZINE":
                    library.addItem(new Magazine(p[1], p[2], p[3]));
                    System.out.println("OK");
                    break;
                case "ADD_REFERENCE":
                    library.addItem(new ReferenceBook(p[1], p[2], p[3]));
                    System.out.println("OK");
                    break;
                case "ADD_MEMBER":
                    library.addMember(createMember(p[1], p[2], p[3]));
                    System.out.println("OK");
                    break;
                case "BORROW":
                    System.out.println(library.borrow(p[1], p[2]));
                    break;
                case "RETURN":
                    System.out.println(library.returnItem(p[1]));
                    break;
                case "ADVANCE":
                    int day = library.advance(Integer.parseInt(p[1]));
                    System.out.println("OK today is day " + day);
                    break;
                case "INVENTORY":
                    printReport(library.inventory());
                    break;
                default:
                    break;
            }
        }
    }

    private static Member createMember(String id, String name, String type) {
        switch (type) {
            case "STUDENT":
                return new Student(id, name);
            case "STAFF":
                return new Staff(id, name);
            default:
                return new Faculty(id, name);
        }
    }

    private static void printReport(List<String> lines) {
        if (lines.isEmpty()) {
            System.out.println("NONE");
        }
        for (String line : lines) {
            System.out.println(line);
        }
    }
}
