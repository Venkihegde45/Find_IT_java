package model;

/**
 * Searchable Interface
 *
 * Defines a simple contract (rule) for any object that can be searched by keyword.
 * Any class implementing this interface must provide a matchesSearch() method.
 */
public interface Searchable {
    /**
     * Checks whether this object matches the given search keyword.
     *
     * @param keyword Text entered by the user (case-insensitive).
     * @return true if the keyword matches this object, false otherwise.
     */
    boolean matchesSearch(String keyword);
}
