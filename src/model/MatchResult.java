package model;

/**
 * MatchResult Class
 *
 * Groups one active LostItem, one active FoundItem, and the human-readable
 * reason explaining why the system considers them a possible match.
 */
public class MatchResult {
    private LostItem lostItem;
    private FoundItem foundItem;
    private String matchReason;

    /**
     * Stores a candidate lost/found pair together with the reason they matched.
     */
    public MatchResult(LostItem lostItem, FoundItem foundItem, String matchReason) {
        this.lostItem = lostItem;
        this.foundItem = foundItem;
        this.matchReason = matchReason;
    }

    public LostItem getLostItem() {
        return lostItem;
    }

    public FoundItem getFoundItem() {
        return foundItem;
    }

    public String getMatchReason() {
        return matchReason;
    }

    /**
     * Prints both reports side by side so a user can check if they are the same item.
     */
    public void displayMatch() {
        System.out.println("==================================================");
        System.out.println(">>> MATCH FOUND! Reason: " + matchReason);
        System.out.println("==================================================");
        System.out.println("LOST REPORT  : #" + lostItem.getId() + " - " + lostItem.getName());
        System.out.println("  Category   : " + lostItem.getCategory());
        System.out.println("  Lost At    : " + lostItem.getLocation() + " on " + lostItem.getDate());
        System.out.println("  Description: " + lostItem.getDescription());
        System.out.println("  Contact    : " + lostItem.getContactInfo());
        System.out.println("--------------------------------------------------");
        System.out.println("FOUND REPORT : #" + foundItem.getId() + " - " + foundItem.getName());
        System.out.println("  Category   : " + foundItem.getCategory());
        System.out.println("  Found At   : " + foundItem.getLocation() + " on " + foundItem.getDate());
        System.out.println("  Description: " + foundItem.getDescription());
        System.out.println("  Claim From : " + foundItem.getStorageLocation());
        System.out.println("==================================================\n");
    }
}
