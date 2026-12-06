package model;

/**
 * Item Class (Abstract Superclass)
 *
 * Represents a generic item reported on campus and holds all fields/methods
 * shared by LostItem and FoundItem.
 *
 * Declared 'abstract' because a report in FindIt must always be either a
 * LostItem or a FoundItem—you should never create a plain "Item" directly.
 */
public abstract class Item implements Searchable {
    // Encapsulation: private fields prevent outside classes from changing values directly
    private int id;
    private String name;
    private String category;
    private String description;
    private String location;
    private String date;
    private String status; // "ACTIVE" when still open, "RETURNED" once resolved

    /**
     * Initializes common fields for any item report.
     * 'this' distinguishes the object's fields from the constructor parameters.
     */
    public Item(int id, String name, String category, String description,
                String location, String date, String status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.status = status;
    }

    // --- Getters and Setters (Encapsulation) ---

    /**
     * Returns the unique Report ID.
     * Marked 'final' so subclasses cannot override or change how IDs are read.
     */
    public final int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    /**
     * Updates the report status (for example, from "ACTIVE" to "RETURNED").
     * Only status has a setter because other fields should not change after reporting.
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Overrides java.lang.Object.toString() to give a short, readable summary
     * instead of Java's default memory-address format.
     */
    @Override
    public String toString() {
        return "[" + getItemType() + " #" + id + "] " + name + " (" + category + ") - Status: " + status;
    }

    // --- Abstract Methods (Implemented by LostItem and FoundItem) ---

    /** Returns "LOST" or "FOUND". */
    public abstract String getItemType();

    /** Prints the full report details to the console. */
    public abstract void displayDetails();

    /** Converts this item into a single '|' separated line for data/items.txt. */
    public abstract String toFileString();

    // --- Searchable Interface Implementation ---

    /**
     * Checks whether the keyword appears in the item's name, category,
     * location, or description (ignoring uppercase/lowercase differences).
     */
    @Override
    public boolean matchesSearch(String keyword) {
        // Reject blank or null search terms immediately
        if (keyword == null || keyword.trim().isEmpty()) {
            return false;
        }

        // Convert to lowercase once so every field comparison is case-insensitive
        String term = keyword.trim().toLowerCase();
        return (name != null && name.toLowerCase().contains(term))
                || (category != null && category.toLowerCase().contains(term))
                || (location != null && location.toLowerCase().contains(term))
                || (description != null && description.toLowerCase().contains(term));
    }
}
