package com.sparkroom.core.cache;

import java.util.Optional;

/**
 * Custom Least-Recently-Used (LRU) Cache skeleton.
 *
 * <p>TODO (Week 3 - DSA Practice):
 * Implement O(1) {@link #get(Object)} and {@link #put(Object, Object)} operations
 * using a HashMap combined with a custom Doubly Linked List (avoiding {@code LinkedHashMap}
 * so you practice pointer manipulation and thread-safe synchronization directly).
 *
 * @param <K> cache key type (e.g., roomId)
 * @param <V> cache value type (e.g., recent message list)
 */
public class LruCache<K, V> {

    private final int capacity;

    public LruCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }

    public Optional<V> get(K key) {
        throw new UnsupportedOperationException("Implement LRU get() in Week 3");
    }

    public void put(K key, V value) {
        throw new UnsupportedOperationException("Implement LRU put() in Week 3");
    }
}
