package model;

/**
 * LostItem Class (Subclass of Item)
 *
 * Represents an item lost by a student or staff member.
 * Inherits common item fields from Item and adds owner contact details.
 */
public class LostItem extends Item {
    // Extra field needed only for lost items so finders know who to contact
    private String contactInfo;

    /**
     * Creates a LostItem.
     * Calls super(...) first to let the parent Item constructor set shared fields.
     */
    public LostItem(int id, String name, String category, String description,
                    String location, String date, String status, String contactInfo) {
        super(id, name, category, description, location, date, status);
        this.contactInfo = contactInfo;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    @Override
    public String getItemType() {
        return "LOST";
    }

    /**
     * Displays all details of this lost item in a clear console card.
     * Overrides the abstract displayDetails() method in Item (Runtime Polymorphism).
     */
    @Override
    public void displayDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Type        : [LOST ITEM REPORT]");
        System.out.println("Report ID   : #" + getId());
        System.out.println("Item Name   : " + getName());
        System.out.println("Category    : " + getCategory());
        System.out.println("Description : " + getDescription());
        System.out.println("Lost At     : " + getLocation());
        System.out.println("Date Lost   : " + getDate());
        System.out.println("Status      : " + getStatus());
        System.out.println("Owner Contact: " + contactInfo);
        System.out.println("----------------------------------------");
    }

    /**
     * Reuses Item.toString() via super.toString() and appends owner contact info.
     */
    @Override
    public String toString() {
        return super.toString() + " | Contact: " + contactInfo;
    }

    /**
     * Builds one '|' separated line so FileStorage can save and reload this LostItem.
     */
    @Override
    public String toFileString() {
        return "LOST|" + getId() + "|" + getName() + "|" + getCategory() + "|"
                + getDescription() + "|" + getLocation() + "|" + getDate() + "|"
                + getStatus() + "|" + contactInfo;
    }
}
