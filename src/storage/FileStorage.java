package storage;

import model.FoundItem;
import model.Item;
import model.LostItem;
import model.MatchResult;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * FileStorage Class
 *
 * Handles persistent storage for FindIt:
 * 1. Saving and loading raw item records in data/items.txt (for program restart).
 * 2. Writing the human-readable summary report in data/campus_report.txt.
 */
public class FileStorage {
    // Path to the machine-readable data file (e.g., "data/items.txt")
    private String filePath;
    // Path to the readable summary file (e.g., "data/campus_report.txt"), or null if disabled
    private String reportFilePath;

    /**
     * Constructor when only item storage is needed.
     */
    public FileStorage(String filePath) {
        this.filePath = filePath;
        this.reportFilePath = null;
    }

    /**
     * Overloaded constructor that also configures the readable campus report file.
     */
    public FileStorage(String filePath, String reportFilePath) {
        this.filePath = filePath;
        this.reportFilePath = reportFilePath;
    }

    public String getReportFilePath() {
        return reportFilePath;
    }

    /**
     * Creates the parent folder (such as "data") if it does not exist yet
     * so writing a new file never fails due to a missing folder.
     */
    private void ensureParentFolder(File file) {
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
    }

    /**
     * Writes all items to filePath so they can be reloaded next time the app starts.
     * Uses try-with-resources so BufferedWriter closes automatically even if an error happens.
     */
    public void saveAll(List<Item> items) throws IOException {
        File file = new File(filePath);
        ensureParentFolder(file);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Item item : items) {
                writer.write(item.toFileString());
                writer.newLine();
            }
        }
    }

    /**
     * Writes a clean, easy-to-read report containing:
     * 1. Missing items (active lost reports)
     * 2. Active found items
     * 3. Possible matches
     * 4. Returned/resolved items
     */
    public void saveCampusReport(List<Item> items, List<MatchResult> matches) throws IOException {
        if (reportFilePath == null) {
            return;
        }

        File reportFile = new File(reportFilePath);
        ensureParentFolder(reportFile);

        // Group items into separate lists so each report section is printed clearly
        List<LostItem> missingItems = new ArrayList<>();
        List<FoundItem> activeFoundItems = new ArrayList<>();
        List<Item> returnedItems = new ArrayList<>();

        for (Item item : items) {
            if ("RETURNED".equalsIgnoreCase(item.getStatus())) {
                returnedItems.add(item);
            } else if (item instanceof LostItem) {
                missingItems.add((LostItem) item);
            } else if (item instanceof FoundItem) {
                activeFoundItems.add((FoundItem) item);
            }
        }

        // try-with-resources automatically closes the file writer when finished
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reportFile))) {
            writer.write("==================================================");
            writer.newLine();
            writer.write("      FINDIT - CAMPUS LOST & FOUND REPORT         ");
            writer.newLine();
            writer.write("==================================================");
            writer.newLine();
            writer.write("Total Reports: " + items.size());
            writer.newLine();
            writer.newLine();

            // Section 1: Active Lost (Missing) Items
            writer.write("--------------------------------------------------");
            writer.newLine();
            writer.write("1. MISSING ITEMS (ACTIVE LOST REPORTS): " + missingItems.size());
            writer.newLine();
            writer.write("--------------------------------------------------");
            writer.newLine();
            if (missingItems.isEmpty()) {
                writer.write("(None)");
                writer.newLine();
            } else {
                for (LostItem lost : missingItems) {
                    writer.write("- #" + lost.getId() + " | " + lost.getName()
                            + " | Category: " + lost.getCategory()
                            + " | Lost At: " + lost.getLocation()
                            + " | Date: " + lost.getDate()
                            + " | Description: " + lost.getDescription()
                            + " | Contact: " + lost.getContactInfo());
                    writer.newLine();
                }
            }
            writer.newLine();

            // Section 2: Active Found Items
            writer.write("--------------------------------------------------");
            writer.newLine();
            writer.write("2. FOUND ITEMS (ACTIVE FOUND REPORTS): " + activeFoundItems.size());
            writer.newLine();
            writer.write("--------------------------------------------------");
            writer.newLine();
            if (activeFoundItems.isEmpty()) {
                writer.write("(None)");
                writer.newLine();
            } else {
                for (FoundItem found : activeFoundItems) {
                    writer.write("- #" + found.getId() + " | " + found.getName()
                            + " | Category: " + found.getCategory()
                            + " | Found At: " + found.getLocation()
                            + " | Date: " + found.getDate()
                            + " | Description: " + found.getDescription()
                            + " | Kept At: " + found.getStorageLocation());
                    writer.newLine();
                }
            }
            writer.newLine();

            // Section 3: Possible Matches between active lost and found items
            writer.write("--------------------------------------------------");
            writer.newLine();
            writer.write("3. POSSIBLE MATCHES: " + matches.size());
            writer.newLine();
            writer.write("--------------------------------------------------");
            writer.newLine();
            if (matches.isEmpty()) {
                writer.write("(None)");
                writer.newLine();
            } else {
                for (int i = 0; i < matches.size(); i++) {
                    MatchResult match = matches.get(i);
                    writer.write((i + 1) + ". Lost #" + match.getLostItem().getId()
                            + " (" + match.getLostItem().getName() + ")"
                            + " <-> Found #" + match.getFoundItem().getId()
                            + " (" + match.getFoundItem().getName() + ")"
                            + " | Reason: " + match.getMatchReason());
                    writer.newLine();
                }
            }
            writer.newLine();

            // Section 4: Returned / Resolved Items
            writer.write("--------------------------------------------------");
            writer.newLine();
            writer.write("4. RETURNED / RESOLVED ITEMS: " + returnedItems.size());
            writer.newLine();
            writer.write("--------------------------------------------------");
            writer.newLine();
            if (returnedItems.isEmpty()) {
                writer.write("(None)");
                writer.newLine();
            } else {
                for (Item returned : returnedItems) {
                    writer.write("- " + returned.toString()
                            + " | Location: " + returned.getLocation()
                            + " | Date: " + returned.getDate());
                    writer.newLine();
                }
            }
            writer.write("==================================================");
            writer.newLine();
        }
    }

    /**
     * Reads saved records from filePath and rebuilds them into LostItem and FoundItem objects.
     * Returns an empty list if the file does not exist yet (e.g., first time running).
     */
    public List<Item> loadAll() {
        List<Item> items = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            return items;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue; // Ignore blank lines in the file
                }

                // Split by '|'. Backslashes (\\|) are required because split() uses regex where '|' means OR.
                String[] parts = line.split("\\|");
                if (parts.length < 9) {
                    System.err.println("Warning: Skipping malformed line in data file: " + line);
                    continue;
                }

                try {
                    String type = parts[0];
                    int id = Integer.parseInt(parts[1]);
                    String name = parts[2];
                    String category = parts[3];
                    String description = parts[4];
                    String location = parts[5];
                    String date = parts[6];
                    String status = parts[7];
                    String extraField = parts[8];

                    if ("LOST".equalsIgnoreCase(type)) {
                        items.add(new LostItem(id, name, category, description, location, date, status, extraField));
                    } else if ("FOUND".equalsIgnoreCase(type)) {
                        items.add(new FoundItem(id, name, category, description, location, date, status, extraField));
                    }
                } catch (NumberFormatException e) {
                    // Protect startup if one line has a corrupted non-numeric ID
                    System.err.println("Warning: Skipping corrupted record (invalid ID): " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading storage file: " + e.getMessage());
        }

        return items;
    }
}
