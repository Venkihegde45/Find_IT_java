package service;

import exception.ItemNotFoundException;
import model.FoundItem;
import model.Item;
import model.LostItem;
import model.MatchResult;
import storage.FileStorage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * LostFoundService Class (Service / Business Logic Layer)
 *
 * Manages all item reports in memory (ArrayList<Item>) and coordinates:
 * - Creating lost and found reports with unique auto-increment IDs
 * - Searching by keyword, category, or location
 * - Finding possible matches between active lost and found items
 * - Marking items as returned
 * - Saving data and campus reports through FileStorage
 */
public class LostFoundService {
    // Dynamic list storing both LostItem and FoundItem objects together (Polymorphism)
    private List<Item> itemList;
    private FileStorage fileStorage;
    // Counter used to assign a unique Report ID to every new item
    private int nextId;

    /**
     * Loads previously saved records from disk, sets the next available ID
     * so IDs never repeat after a restart, and prepares the campus report file.
     */
    public LostFoundService(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
        this.itemList = fileStorage.loadAll();

        // Find the highest existing ID (starting from baseline 100 -> first ID is 101)
        int maxId = 100;
        for (Item item : itemList) {
            if (item.getId() > maxId) {
                maxId = item.getId();
            }
        }
        this.nextId = maxId + 1;

        // Generate/refresh the readable campus report file right on startup
        saveCampusReport();
    }

    /**
     * Replaces '|' with '/' so user-entered text cannot break the '|' file delimiter.
     */
    private String sanitize(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("|", "/").trim();
    }

    /**
     * Creates a new ACTIVE LostItem, assigns a unique ID, adds it to itemList,
     * and saves both data files.
     */
    public LostItem reportLostItem(String name, String category, String description,
                                   String location, String date, String contactInfo) {
        int id = nextId++; // Assign current ID, then increment counter for the next report
        LostItem lostItem = new LostItem(
                id,
                sanitize(name),
                sanitize(category),
                sanitize(description),
                sanitize(location),
                sanitize(date),
                "ACTIVE",
                sanitize(contactInfo)
        );
        itemList.add(lostItem);
        saveData();
        return lostItem;
    }

    /**
     * Creates a new ACTIVE FoundItem, assigns a unique ID, adds it to itemList,
     * and saves both data files.
     */
    public FoundItem reportFoundItem(String name, String category, String description,
                                     String location, String date, String storageLocation) {
        int id = nextId++;
        FoundItem foundItem = new FoundItem(
                id,
                sanitize(name),
                sanitize(category),
                sanitize(description),
                sanitize(location),
                sanitize(date),
                "ACTIVE",
                sanitize(storageLocation)
        );
        itemList.add(foundItem);
        saveData();
        return foundItem;
    }

    /**
     * Returns a shallow copy of itemList so callers can display items
     * without accidentally modifying our internal list directly.
     */
    public List<Item> getAllReports() {
        return new ArrayList<>(itemList);
    }

    /**
     * Searches across name, category, location, and description (case-insensitive).
     */
    public List<Item> searchItems(String keyword) {
        List<Item> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }

        for (Item item : itemList) {
            // Calls Item.matchesSearch() defined by the Searchable interface
            if (item.matchesSearch(keyword)) {
                results.add(item);
            }
        }
        return results;
    }

    /**
     * Returns all items whose category matches exactly (ignoring uppercase/lowercase).
     */
    public List<Item> searchByCategory(String category) {
        List<Item> results = new ArrayList<>();
        if (category == null || category.trim().isEmpty()) {
            return results;
        }

        for (Item item : itemList) {
            if (item.getCategory().equalsIgnoreCase(category.trim())) {
                results.add(item);
            }
        }
        return results;
    }

    /**
     * Returns all items whose location contains the given text (case-insensitive).
     */
    public List<Item> searchByLocation(String location) {
        List<Item> results = new ArrayList<>();
        if (location == null || location.trim().isEmpty()) {
            return results;
        }

        String loc = location.trim().toLowerCase();
        for (Item item : itemList) {
            if (item.getLocation().toLowerCase().contains(loc)) {
                results.add(item);
            }
        }
        return results;
    }

    /**
     * Looks up a report by its numeric ID.
     * Throws ItemNotFoundException when no report has that ID.
     */
    public Item findItemById(int id) throws ItemNotFoundException {
        for (Item item : itemList) {
            if (item.getId() == id) {
                return item;
            }
        }
        throw new ItemNotFoundException("Item with Report ID #" + id + " was not found.");
    }

    /**
     * Compares ACTIVE lost items with ACTIVE found items to suggest possible matches.
     *
     * Rules:
     * 1. Ignore already RETURNED items, and never compare Lost-vs-Lost or Found-vs-Found.
     * 2. Suggest a pair if any of these three conditions holds:
     *    a) Same category AND similar item name
     *    b) Similar item name AND matching/overlapping location
     *    c) Same category AND shared meaningful words in description
     */
    public List<MatchResult> findPossibleMatches() {
        List<MatchResult> matches = new ArrayList<>();

        List<LostItem> activeLost = new ArrayList<>();
        List<FoundItem> activeFound = new ArrayList<>();

        // Step 1: Collect only ACTIVE items separated into Lost and Found lists
        for (Item item : itemList) {
            if ("ACTIVE".equalsIgnoreCase(item.getStatus())) {
                if (item instanceof LostItem) {
                    activeLost.add((LostItem) item);
                } else if (item instanceof FoundItem) {
                    activeFound.add((FoundItem) item);
                }
            }
        }

        // Step 2: Compare every active lost item against every active found item
        for (LostItem lost : activeLost) {
            for (FoundItem found : activeFound) {
                boolean categoryMatch = lost.getCategory().equalsIgnoreCase(found.getCategory());
                boolean nameMatch = checkTextOverlap(lost.getName(), found.getName());
                boolean locationMatch = checkLocationOverlap(lost.getLocation(), found.getLocation());
                boolean descMatch = checkTextOverlap(lost.getDescription(), found.getDescription());

                // Rule 1: Category + Name match (strongest indicator)
                if (categoryMatch && nameMatch) {
                    String reason = "Same Category ('" + lost.getCategory() + "') & Similar Name";
                    if (locationMatch) {
                        reason += " & Matching Location ('" + lost.getLocation() + "')";
                    }
                    matches.add(new MatchResult(lost, found, reason));
                }
                // Rule 2: Similar Name + Similar Location (helps even if category differed)
                else if (nameMatch && locationMatch) {
                    matches.add(new MatchResult(lost, found, "Matching Name & Similar Location ('" + lost.getLocation() + "')"));
                }
                // Rule 3: Same Category + Shared Description keywords
                else if (categoryMatch && descMatch) {
                    matches.add(new MatchResult(lost, found, "Same Category ('" + lost.getCategory() + "') & Similar Description details"));
                }
            }
        }

        return matches;
    }

    /**
     * Checks if two texts either contain one another or share any meaningful word.
     */
    private boolean checkTextOverlap(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return false;
        }

        String t1 = text1.toLowerCase().trim();
        String t2 = text2.toLowerCase().trim();

        // Quick check: e.g., "bottle" is contained inside "blue water bottle"
        if (t1.contains(t2) || t2.contains(t1)) {
            return true;
        }

        // Split both texts on spaces and compare meaningful words one by one
        String[] words1 = t1.split(" ");
        String[] words2 = t2.split(" ");

        for (String w1 : words1) {
            String word1 = w1.trim();
            if (isMeaningfulWord(word1)) {
                for (String w2 : words2) {
                    String word2 = w2.trim();
                    if (word1.equalsIgnoreCase(word2)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks if one location name contains the other (e.g., "Cafeteria" and "Cafeteria 1st Floor").
     */
    private boolean checkLocationOverlap(String loc1, String loc2) {
        if (loc1 == null || loc2 == null) {
            return false;
        }
        String l1 = loc1.toLowerCase().trim();
        String l2 = loc2.toLowerCase().trim();
        return l1.contains(l2) || l2.contains(l1);
    }

    /**
     * Ignores very short words (<= 2 letters) and common filler words
     * so words like "the" or "and" do not cause false matches.
     */
    private boolean isMeaningfulWord(String word) {
        if (word == null || word.length() <= 2) {
            return false;
        }
        String[] stopWords = {"the", "and", "for", "with", "from", "near", "has", "lost", "found", "this", "that"};
        for (String stop : stopWords) {
            if (word.equalsIgnoreCase(stop)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Marks a single report as RETURNED and saves the update to disk.
     */
    public void markItemAsReturned(int id) throws ItemNotFoundException {
        Item item = findItemById(id);
        item.setStatus("RETURNED");
        saveData();
    }

    /**
     * Marks both a matched Lost report and Found report as RETURNED together.
     */
    public void markItemPairAsReturned(int lostId, int foundId) throws ItemNotFoundException {
        Item lost = findItemById(lostId);
        Item found = findItemById(foundId);

        lost.setStatus("RETURNED");
        found.setStatus("RETURNED");
        saveData();
    }

    /**
     * Saves all records to data/items.txt and updates the readable campus report file.
     */
    public void saveData() {
        try {
            fileStorage.saveAll(itemList);
            fileStorage.saveCampusReport(itemList, findPossibleMatches());
        } catch (IOException e) {
            System.err.println("Error saving records to file: " + e.getMessage());
        }
    }

    /**
     * Writes all missing items, found items, possible matches, and returned items
     * into the readable campus report file. Returns true if saving succeeded.
     */
    public boolean saveCampusReport() {
        try {
            fileStorage.saveCampusReport(itemList, findPossibleMatches());
            return true;
        } catch (IOException e) {
            System.err.println("Error saving campus report file: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns the configured campus report file path for display to the user.
     */
    public String getReportFilePath() {
        return fileStorage.getReportFilePath();
    }
}
