package exception;

/**
 * ItemNotFoundException (Custom Checked Exception)
 *
 * Thrown by LostFoundService when a user enters a Report ID that does not exist.
 * Extending Exception forces callers (like Main) to handle the missing ID cleanly
 * using a try-catch block instead of crashing.
 */
public class ItemNotFoundException extends Exception {
    /**
     * Passes the error message up to the parent Exception class.
     */
    public ItemNotFoundException(String message) {
        super(message);
    }
}
