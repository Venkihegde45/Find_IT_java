import exception.ItemNotFoundException;
import model.FoundItem;
import model.Item;
import model.LostItem;
import model.MatchResult;
import service.LostFoundService;
import storage.FileStorage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Main Class (Console User Interface Layer)
 *
 * Entry point of the FindIt application.
 * Displays the menu, validates keyboard input, and delegates all business logic
 * and storage work to LostFoundService.
 */
public class Main {
    // File paths stored as constants so they are easy to find and cannot be modified
    private static final String DATA_FILE = "data/items.txt";
    private static final String REPORT_FILE = "data/campus_report.txt";

    // Shared service and Scanner used by all menu handler methods
    private static LostFoundService service;
    private static Scanner scanner;

    /**
     * Program starts here: initializes storage/service and runs the menu loop
     * until the user selects Option 8 (Exit).
     */
    public static void main(String[] args) {
        FileStorage storage = new FileStorage(DATA_FILE, REPORT_FILE);
        service = new LostFoundService(storage);
        scanner = new Scanner(System.in);

        System.out.println("==================================================");
        System.out.println("   WELCOME TO FINDIT: LOST & FOUND SYSTEM");
        System.out.println("   College Campus Item Recovery Application");
        System.out.println("==================================================");

        boolean running = true;
        while (running) {
            displayMenu();
            int choice = readIntChoice("Enter your choice (1-8): ");

            switch (choice) {
                case 1:
                    handleReportLost();
                    break;
                case 2:
                    handleReportFound();
                    break;
                case 3:
                    handleViewAll();
                    break;
                case 4:
                    handleSearch();
                    break;
                case 5:
                    handleFindMatches();
                    break;
                case 6:
                    handleMarkReturned();
                    break;
                case 7:
                    handleSaveReportToFile();
                    break;
                case 8:
                    // Save one last time before closing resources and ending the loop
                    System.out.println("\nThank you for using FindIt. Have a great day!");
                    service.saveData();
                    running = false;
                    break;
                default:
                    System.out.println("\n[!] Invalid choice. Please enter a number between 1 and 8.");
            }
        }

        scanner.close();
    }

    /**
     * Prints the main menu options to the console.
     */
    private static void displayMenu() {
        System.out.println("\n========================================");
        System.out.println("             FINDIT SYSTEM              ");
        System.out.println("       LOST AND FOUND MANAGEMENT        ");
        System.out.println("========================================");
        System.out.println(" 1. Report a Lost Item");
        System.out.println(" 2. Report a Found Item");
        System.out.println(" 3. View All Reports");
        System.out.println(" 4. Search for an Item");
        System.out.println(" 5. Find Possible Matches");
        System.out.println(" 6. Mark Item as Returned");
        System.out.println(" 7. Save Report to File");
        System.out.println(" 8. Exit");
        System.out.println("========================================");
    }

    /**
     * Option 1: Collects details for a lost item and saves the report.
     */
    private static void handleReportLost() {
        System.out.println("\n--- [REPORT A LOST ITEM] ---");
        String name = readRequiredString("Enter item name (e.g., 'Blue Water Bottle'): ");
        String category = readCategory();
        String description = readRequiredString("Enter detailed description (color, brand, marks): ");
        String location = readRequiredString("Enter location where lost (e.g., 'Computer Lab 2'): ");
        String date = readDateInput("Enter date lost (YYYY-MM-DD or press Enter for today): ");
        String contact = readRequiredString("Enter your contact information (phone/email): ");

        LostItem item = service.reportLostItem(name, category, description, location, date, contact);
        System.out.println("\n[SUCCESS] Lost item reported successfully!");
        System.out.println("Generated Report ID: #" + item.getId());
    }

    /**
     * Option 2: Collects details for a found item and saves the report.
     */
    private static void handleReportFound() {
        System.out.println("\n--- [REPORT A FOUND ITEM] ---");
        String name = readRequiredString("Enter item name (e.g., 'Stainless Steel Bottle'): ");
        String category = readCategory();
        String description = readRequiredString("Enter detailed description: ");
        String location = readRequiredString("Enter location where found (e.g., 'Library 1st Floor'): ");
        String date = readDateInput("Enter date found (YYYY-MM-DD or press Enter for today): ");
        String storage = readRequiredString("Where is the item currently kept? (e.g., 'Security Desk'): ");

        FoundItem item = service.reportFoundItem(name, category, description, location, date, storage);
        System.out.println("\n[SUCCESS] Found item reported successfully!");
        System.out.println("Generated Report ID: #" + item.getId());
    }

    /**
     * Option 3: Displays all stored lost and found reports using Runtime Polymorphism.
     */
    private static void handleViewAll() {
        System.out.println("\n--- [ALL REPORTED ITEMS] ---");
        List<Item> items = service.getAllReports();

        if (items.isEmpty()) {
            System.out.println("No item reports found in the system.");
            return;
        }

        System.out.println("Total reports found: " + items.size());
        for (Item item : items) {
            // Calls LostItem.displayDetails() or FoundItem.displayDetails() depending on the object
            item.displayDetails();
        }
    }

    /**
     * Option 4: Lets the user search by keyword, category, or location.
     */
    private static void handleSearch() {
        System.out.println("\n--- [SEARCH FOR AN ITEM] ---");
        System.out.println("Search Options:");
        System.out.println(" 1. General Keyword Search (Name, Description, Location, Category)");
        System.out.println(" 2. Search by Category");
        System.out.println(" 3. Search by Location");
        int option = readIntChoice("Select search type (1-3): ");

        List<Item> results;
        switch (option) {
            case 1:
                String keyword = readRequiredString("Enter search keyword: ");
                results = service.searchItems(keyword);
                break;
            case 2:
                String cat = readCategory();
                results = service.searchByCategory(cat);
                break;
            case 3:
                String loc = readRequiredString("Enter location to search: ");
                results = service.searchByLocation(loc);
                break;
            default:
                System.out.println("Invalid search option.");
                return;
        }

        if (results.isEmpty()) {
            System.out.println("\n[i] No matching reports found.");
        } else {
            System.out.println("\nMatching reports found: " + results.size());
            for (Item item : results) {
                item.displayDetails();
            }
        }
    }

    /**
     * Option 5: Finds possible lost/found matches and optionally marks a pair as returned.
     */
    private static void handleFindMatches() {
        System.out.println("\n--- [FIND POSSIBLE MATCHES] ---");
        System.out.println("Comparing active Lost reports with active Found reports...");

        List<MatchResult> matches = service.findPossibleMatches();

        if (matches.isEmpty()) {
            System.out.println("\n[i] No potential matches found at this time.");
            System.out.println("Ensure both active LOST and FOUND reports exist with similar categories, names, or locations.");
            return;
        }

        System.out.println("\nFound " + matches.size() + " possible match(es):\n");
        for (int i = 0; i < matches.size(); i++) {
            System.out.println("Match #" + (i + 1) + ":");
            matches.get(i).displayMatch();
        }

        // Let the user confirm and close both matched reports right away
        System.out.print("Would you like to resolve a match and mark both items as returned? (y/n): ");
        String answer = scanner.nextLine().trim();
        if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
            int lostId = readIntChoice("Enter the Lost Report ID: ");
            int foundId = readIntChoice("Enter the Found Report ID: ");
            try {
                service.markItemPairAsReturned(lostId, foundId);
                System.out.println("\n[SUCCESS] Reports #" + lostId + " and #" + foundId + " have been marked as RETURNED!");
            } catch (ItemNotFoundException e) {
                System.out.println("\n[ERROR] " + e.getMessage());
            }
        }
    }

    /**
     * Option 6: Updates a report's status to RETURNED after confirming with the user.
     */
    private static void handleMarkReturned() {
        System.out.println("\n--- [MARK ITEM AS RETURNED] ---");
        int id = readIntChoice("Enter Report ID to update: ");

        try {
            Item item = service.findItemById(id);
            System.out.println("\nSelected Item:");
            item.displayDetails();

            if ("RETURNED".equalsIgnoreCase(item.getStatus())) {
                System.out.println("[i] This report is ALREADY marked as RETURNED.");
                return;
            }

            System.out.print("Confirm marking Report #" + id + " as RETURNED? (y/n): ");
            String confirm = scanner.nextLine().trim();
            if (confirm.equalsIgnoreCase("y") || confirm.equalsIgnoreCase("yes")) {
                service.markItemAsReturned(id);
                System.out.println("\n[SUCCESS] Report #" + id + " status successfully updated to RETURNED.");
            } else {
                System.out.println("Operation canceled.");
            }
        } catch (ItemNotFoundException e) {
            // Caught gracefully if the user enters a non-existent ID
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    /**
     * Option 7: Writes all missing, found, matched, and returned items to data/campus_report.txt.
     */
    private static void handleSaveReportToFile() {
        System.out.println("\n--- [SAVE REPORT TO FILE] ---");
        boolean saved = service.saveCampusReport();
        if (saved) {
            int total = service.getAllReports().size();
            System.out.println("[SUCCESS] Saved all missing, found, matched, and returned items!");
            System.out.println("Total items saved: " + total);
            System.out.println("Report file path : " + service.getReportFilePath());
        } else {
            System.out.println("[ERROR] Could not save the report file.");
        }
    }

    // --- Input Validation Helper Methods ---

    /**
     * Keeps prompting until the user enters a non-empty text value.
     */
    private static String readRequiredString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[!] Field cannot be empty. Please enter a valid value.");
        }
    }

    /**
     * Lets the user choose a standard category (1-4) or enter a custom one (5).
     */
    private static String readCategory() {
        System.out.println("Select Category:");
        System.out.println(" 1. Electronics (Phones, Chargers, Laptops, Earphones)");
        System.out.println(" 2. ID Cards & Documents (College ID, Wallets, Cards)");
        System.out.println(" 3. Books & Stationery (Notebooks, Textbooks, Pouches)");
        System.out.println(" 4. Personal Accessories (Bottles, Keys, Umbrellas, Bags)");
        System.out.println(" 5. Other");

        while (true) {
            int catChoice = readIntChoice("Enter category choice (1-5): ");
            switch (catChoice) {
                case 1: return "Electronics";
                case 2: return "ID Cards & Documents";
                case 3: return "Books & Stationery";
                case 4: return "Personal Accessories";
                case 5: return readRequiredString("Enter custom category name: ");
                default:
                    System.out.println("[!] Invalid choice. Please select 1 to 5.");
            }
        }
    }

    /**
     * Reads a date string, or defaults to today's date (yyyy-MM-dd) if left blank.
     */
    private static String readDateInput(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        return input;
    }

    /**
     * Safely reads a whole number using nextLine() + Integer.parseInt().
     * Using nextLine() avoids Scanner newline bugs, and try-catch stops non-numbers from crashing.
     */
    private static int readIntChoice(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Please enter a valid whole number.");
            }
        }
    }
}
