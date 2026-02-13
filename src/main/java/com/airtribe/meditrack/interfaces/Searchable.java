package com.airtribe.meditrack.interfaces;

import java.util.List;

/**
 * Interface for entities that support keyword-based search.
 * Demonstrates interface with default method.
 */
public interface Searchable {

    /**
     * Search for matches based on a keyword.
     * @param keyword the search term
     * @return true if the entity matches the keyword
     */
    boolean search(String keyword);

    /**
     * Default helper method to check if a field contains a keyword (case-insensitive).
     * @param field the field value to check
     * @param keyword the search term
     * @return true if the field contains the keyword
     */
    default boolean matchesKeyword(String field, String keyword) {
        if (field == null || keyword == null) return false;
        return field.toLowerCase().contains(keyword.toLowerCase());
    }
}
