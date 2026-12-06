package model;

/**
 * FoundItem Class (Subclass of Item)
 *
 * Represents an item found on campus.
 * Inherits common item fields from Item and adds where the item is kept safe.
 */
public class FoundItem extends Item {
    // Extra field needed only for found items (e.g., "Security Desk" or "Lab 2")
    private String storageLocation;

    /**
     * Creates a FoundItem.
     * Calls super(...) first to let the parent Item constructor set shared fields.
     */
    public FoundItem(int id, String name, String category, String description,
                     String location, String date, String status, String storageLocation) {
        super(id, name, category, description, location, date, status);
        this.storageLocation = storageLocation;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    @Override
    public String getItemType() {
        return "FOUND";
    }

    /**
     * Displays all details of this found item in a clear console card.
     * Overrides the abstract displayDetails() method in Item (Runtime Polymorphism).
     */
    @Override
    public void displayDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Type        : [FOUND ITEM REPORT]");
        System.out.println("Report ID   : #" + getId());
        System.out.println("Item Name   : " + getName());
        System.out.println("Category    : " + getCategory());
        System.out.println("Description : " + getDescription());
        System.out.println("Found At    : " + getLocation());
        System.out.println("Date Found  : " + getDate());
        System.out.println("Status      : " + getStatus());
        System.out.println("Kept At     : " + storageLocation);
        System.out.println("----------------------------------------");
    }

    /**
     * Reuses Item.toString() via super.toString() and appends where the item is kept.
     */
    @Override
    public String toString() {
        return super.toString() + " | Kept At: " + storageLocation;
    }

    /**
     * Builds one '|' separated line so FileStorage can save and reload this FoundItem.
     */
    @Override
    public String toFileString() {
        return "FOUND|" + getId() + "|" + getName() + "|" + getCategory() + "|"
                + getDescription() + "|" + getLocation() + "|" + getDate() + "|"
                + getStatus() + "|" + storageLocation;
    }
}
