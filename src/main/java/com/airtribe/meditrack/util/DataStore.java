package com.airtribe.meditrack.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Generic data store backed by ArrayList and HashMap.
 * Demonstrates Java generics with CRUD operations.
 *
 * @param <T> the type of entity stored
 */
public class DataStore<T> {

    private final List<T> items;
    private final Map<String, T> indexById;

    public DataStore() {
        this.items = new ArrayList<>();
        this.indexById = new HashMap<>();
    }

    /**
     * Add an item with a given ID.
     */
    public void add(String id, T item) {
        items.add(item);
        indexById.put(id, item);
    }

    /**
     * Get an item by its ID.
     */
    public T getById(String id) {
        return indexById.get(id);
    }

    /**
     * Get all stored items.
     */
    public List<T> getAll() {
        return new ArrayList<>(items);
    }

    /**
     * Update an item at a given ID.
     */
    public boolean update(String id, T newItem) {
        T existing = indexById.get(id);
        if (existing == null)
            return false;
        int idx = items.indexOf(existing);
        if (idx >= 0) {
            items.set(idx, newItem);
        }
        indexById.put(id, newItem);
        return true;
    }

    /**
     * Remove an item by ID.
     */
    public boolean remove(String id) {
        T existing = indexById.remove(id);
        if (existing == null)
            return false;
        items.remove(existing);
        return true;
    }

    /**
     * Check if an ID exists.
     */
    public boolean contains(String id) {
        return indexById.containsKey(id);
    }

    /**
     * Get the count of items.
     */
    public int size() {
        return items.size();
    }

    /**
     * Filter items using a predicate (supports lambda expressions).
     */
    public List<T> filter(Predicate<T> predicate) {
        return items.stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    /**
     * Clear all items.
     */
    public void clear() {
        items.clear();
        indexById.clear();
    }
}
