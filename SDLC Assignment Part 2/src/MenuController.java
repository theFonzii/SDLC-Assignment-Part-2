import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * This class will present a simple on-screen menu (console) and loops until the user chooses Exit.
 * All ValidationExceptions are caught here and shown to the user.
 */

public class MenuController {
    private final PatronService service;
    private final Scanner scanner = new Scanner(System.in); // don't close System.in

    public MenuController(PatronService service) {
        this.service = service;
    }

    public void run() {
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> importFromFile();
                case "2" -> addManually();
                case "3" -> removeById();
                case "4" -> listPatrons();
                case "5" -> { System.out.println("Goodbye!"); return; }
                default -> System.out.println("Invalid option. Please select 1-5.");
            }
            System.out.println(); // blank line between operations
        }
    }

    private void printMenu() {
        System.out.println("=== Library Management System (LMS) ===");
        System.out.println("Currently loaded patrons: " + service.count());
        System.out.println("1) Import patrons from file");
        System.out.println("2) Add patron manually");
        System.out.println("3) Remove patron by ID");
        System.out.println("4) List patrons");
        System.out.println("5) Exit");
        System.out.print("Select option: ");
    }

    private void importFromFile() {
        try {
            System.out.print("Enter file path: ");
            String pathStr = scanner.nextLine().trim();
            Path path = Path.of(pathStr);

            if (!Files.exists(path)) {
                System.out.println("File not found: " + path);
                return;
            }
            var report = service.importFromFile(path);
            System.out.println(report.toSummaryString());
        } catch (IOException ioe) {
            System.out.println("Error reading file: " + ioe.getMessage());
        } catch (ValidationException ve) {
            // Should not occur here because importer accounts for per-line errors,
            // but redundancy is applied for thoroughness.
            System.out.println("Import failed: " + ve.getMessage());
        }
    }

    private void addManually() {
        try {
            System.out.print("Enter 7-digit ID: ");
            String id = scanner.nextLine();

            System.out.print("Enter full name: ");
            String name = scanner.nextLine();

            System.out.print("Enter mailing address: ");
            String address = scanner.nextLine();

            System.out.print("Enter current overdue fine (0–250, no $): ");
            String fine = scanner.nextLine();

            service.add(id, name, address, fine);
            System.out.println("Patron added.");
        } catch (ValidationException ve) {
            System.out.println("Cannot add patron: " + ve.getMessage());
        }
    }

    private void removeById() {
        try {
            System.out.print("Enter 7-digit ID to remove: ");
            String id = scanner.nextLine();
            boolean removed = service.remove(id);
            if (removed) System.out.println("Patron removed.");
            else System.out.println("No patron found with that ID.");
        } catch (ValidationException ve) {
            System.out.println("Cannot remove patron: " + ve.getMessage());
        }
    }

    private void listPatrons() {
        List<Patron> patrons = service.listAll();
        if (patrons.isEmpty()) {
            System.out.println("No patrons loaded.");
            return;
        }
        // Printing a simple table
        System.out.println("ID      | NAME                         | ADDRESS                                  | FINE");
        System.out.println("--------+------------------------------+------------------------------------------+------");
        for (Patron p : patrons) {
            System.out.printf("%-7s | %-28s | %-40s | %s%n",
                    p.getId(),
                    truncate(p.getName(), 28),
                    truncate(p.getAddress(), 40),
                    p.getFine().toPlainString());
        }
    }

    private String truncate(String s, int max) {
        if (s.length() <= max) return s;
        return s.substring(0, Math.max(0, max - 3)) + "...";
    }
}