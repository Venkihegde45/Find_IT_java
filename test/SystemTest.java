package test;

import exception.ItemNotFoundException;
import model.FoundItem;
import model.Item;
import model.LostItem;
import model.MatchResult;
import service.LostFoundService;
import storage.FileStorage;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

/**
 * SystemTest
 * 
 * Comprehensive automated test suite to verify every feature of FindIt:
 * 1. Adding Lost and Found reports
 * 2. ID Generation
 * 3. Viewing reports (Polymorphism)
 * 4. Case-insensitive searching (Interface)
 * 5. Rule-based matching
 * 6. Marking as Returned
 * 7. Persistence (Saving and Loading)
 * 8. Exception handling on invalid IDs
 * 9. Generating readable campus report file
 */
public class SystemTest {
    private static final String TEST_FILE = "data/test_items.txt";
    private static final String TEST_REPORT_FILE = "data/test_campus_report.txt";

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   RUNNING AUTOMATED TEST SUITE FOR FINDIT SYSTEM  ");
        System.out.println("==================================================");

        // Clean up any existing test files
        File file = new File(TEST_FILE);
        if (file.exists()) {
            file.delete();
        }
        File reportFile = new File(TEST_REPORT_FILE);
        if (reportFile.exists()) {
            reportFile.delete();
        }

        int passed = 0;
        int total = 0;

        // Test 1: Add Lost Item
        total++;
        FileStorage storage = new FileStorage(TEST_FILE, TEST_REPORT_FILE);
        LostFoundService service = new LostFoundService(storage);
        LostItem lost1 = service.reportLostItem(
                "Blue Milton Water Bottle",
                "Personal Accessories",
                "Blue 1-litre stainless steel bottle with minor scratch near base",
                "Computer Lab 2",
                "2026-11-01",
                "alice@college.edu / 9876543210"
        );
        if (lost1.getId() == 101 && "ACTIVE".equals(lost1.getStatus())) {
            System.out.println("[PASS] Test 1: Report Lost Item (ID: #" + lost1.getId() + ")");
            passed++;
        } else {
            System.err.println("[FAIL] Test 1: Report Lost Item failed.");
        }

        // Test 2: Add Found Item
        total++;
        FoundItem found1 = service.reportFoundItem(
                "Milton Water Bottle",
                "Personal Accessories",
                "Blue metallic water bottle found near bench",
                "Computer Lab 2",
                "2026-11-01",
                "Lab Assistant Desk, Room 204"
        );
        if (found1.getId() == 102 && "ACTIVE".equals(found1.getStatus())) {
            System.out.println("[PASS] Test 2: Report Found Item (ID: #" + found1.getId() + ")");
            passed++;
        } else {
            System.err.println("[FAIL] Test 2: Report Found Item failed.");
        }

        // Test 3: Add an unrelated item
        total++;
        LostItem lost2 = service.reportLostItem(
                "Engineering Mathematics Textbook",
                "Books & Stationery",
                "Higher Engineering Mathematics by B.S. Grewal",
                "Library 1st Floor",
                "2026-10-30",
                "bob@college.edu"
        );
        if (lost2.getId() == 103) {
            System.out.println("[PASS] Test 3: Unique Auto-increment ID Assignment (ID: #" + lost2.getId() + ")");
            passed++;
        } else {
            System.err.println("[FAIL] Test 3: Unique ID failed.");
        }

        // Test 4: View All Reports
        total++;
        List<Item> allReports = service.getAllReports();
        if (allReports.size() == 3) {
            System.out.println("[PASS] Test 4: View All Reports (Count: " + allReports.size() + ")");
            passed++;
        } else {
            System.err.println("[FAIL] Test 4: View All Reports count mismatch.");
        }

        // Test 5: Search functionality (Case-insensitive)
        total++;
        List<Item> searchResults = service.searchItems("milton");
        if (searchResults.size() == 2) {
            System.out.println("[PASS] Test 5: Keyword Search across items ('milton' matched 2 items)");
            passed++;
        } else {
            System.err.println("[FAIL] Test 5: Search failed. Expected 2, got " + searchResults.size());
        }

        // Test 6: Search by Category
        total++;
        List<Item> books = service.searchByCategory("Books & Stationery");
        if (books.size() == 1 && books.get(0).getId() == 103) {
            System.out.println("[PASS] Test 6: Search by Category");
            passed++;
        } else {
            System.err.println("[FAIL] Test 6: Search by category failed.");
        }

        // Test 7: Intelligent Possible Match Detection
        total++;
        List<MatchResult> matches = service.findPossibleMatches();
        if (matches.size() == 1 
                && matches.get(0).getLostItem().getId() == 101 
                && matches.get(0).getFoundItem().getId() == 102) {
            System.out.println("[PASS] Test 7: Rule-Based Possible Match Detection");
            System.out.println("       Match Reason: " + matches.get(0).getMatchReason());
            passed++;
        } else {
            System.err.println("[FAIL] Test 7: Matching algorithm failed. Expected 1 match, found " + matches.size());
        }

        // Test 8: Status Update (Mark Returned)
        total++;
        try {
            service.markItemPairAsReturned(101, 102);
            Item updatedLost = service.findItemById(101);
            Item updatedFound = service.findItemById(102);
            if ("RETURNED".equals(updatedLost.getStatus()) && "RETURNED".equals(updatedFound.getStatus())) {
                System.out.println("[PASS] Test 8: Mark Matched Pair as RETURNED");
                passed++;
            } else {
                System.err.println("[FAIL] Test 8: Status was not updated to RETURNED.");
            }
        } catch (ItemNotFoundException e) {
            System.err.println("[FAIL] Test 8: Exception during mark returned: " + e.getMessage());
        }

        // Test 9: Match Exclusion for RETURNED items
        total++;
        List<MatchResult> activeMatchesAfterResolve = service.findPossibleMatches();
        if (activeMatchesAfterResolve.isEmpty()) {
            System.out.println("[PASS] Test 9: Resolved/Returned Items are Excluded from Future Matches");
            passed++;
        } else {
            System.err.println("[FAIL] Test 9: Returned items should not appear as active matches.");
        }

        // Test 10: Exception Handling for Non-existent ID
        total++;
        try {
            service.findItemById(999);
            System.err.println("[FAIL] Test 10: Expected ItemNotFoundException was not thrown.");
        } catch (ItemNotFoundException e) {
            System.out.println("[PASS] Test 10: ItemNotFoundException correctly thrown for ID #999 (" + e.getMessage() + ")");
            passed++;
        }

        // Test 11: File Persistence (Restart Simulation)
        total++;
        // Create a new service instance pointing to the same file (simulating restarting the app)
        LostFoundService reloadedService = new LostFoundService(storage);
        List<Item> reloadedItems = reloadedService.getAllReports();
        if (reloadedItems.size() == 3) {
            Item item101 = null;
            for (Item it : reloadedItems) {
                if (it.getId() == 101) item101 = it;
            }
            if (item101 != null && "RETURNED".equals(item101.getStatus()) && item101 instanceof LostItem) {
                System.out.println("[PASS] Test 11: File Persistence & Data Restoration on Restart");
                passed++;
            } else {
                System.err.println("[FAIL] Test 11: Persisted item state mismatch.");
            }
        } else {
            System.err.println("[FAIL] Test 11: Reloaded count mismatch. Expected 3, got " + reloadedItems.size());
        }

        // Test 12: Readable Campus Report File Generation
        total++;
        boolean reportSaved = reloadedService.saveCampusReport();
        boolean hasMissingSection = false;
        boolean hasReturnedSection = false;
        boolean hasLost2Item = false;
        if (reportSaved && reportFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(reportFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("1. MISSING ITEMS")) {
                        hasMissingSection = true;
                    }
                    if (line.contains("4. RETURNED / RESOLVED ITEMS")) {
                        hasReturnedSection = true;
                    }
                    if (line.contains("Engineering Mathematics Textbook")) {
                        hasLost2Item = true;
                    }
                }
            } catch (IOException e) {
                System.err.println("[FAIL] Test 12: Error reading generated report: " + e.getMessage());
            }
        }
        if (reportSaved && hasMissingSection && hasReturnedSection && hasLost2Item) {
            System.out.println("[PASS] Test 12: Campus Report File Created with Missing & Returned Sections");
            passed++;
        } else {
            System.err.println("[FAIL] Test 12: Campus report file verification failed.");
        }

        // Clean up test files
        if (file.exists()) {
            file.delete();
        }
        if (reportFile.exists()) {
            reportFile.delete();
        }

        System.out.println("==================================================");
        System.out.println("TEST SUMMARY: " + passed + " / " + total + " TESTS PASSED");
        if (passed == total) {
            System.out.println("ALL SYSTEM TESTS PASSED SUCCESSFULLY! :)");
        } else {
            System.out.println("SOME TESTS FAILED! CHECK OUTPUT ABOVE.");
        }
        System.out.println("==================================================");
    }
}
