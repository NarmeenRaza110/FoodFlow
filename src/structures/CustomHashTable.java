package structures;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom HashTable with Separate Chaining for fast Order ID lookup and collision demonstration.
 */
public class CustomHashTable<K, V> {
    public static class Entry<K, V> {
        public final K key;
        public V value;
        public Entry<K, V> next;

        public Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private Entry<K, V>[] buckets;
    private int capacity;
    private int size;
    private int collisions;

    @SuppressWarnings("unchecked")
    public CustomHashTable(int capacity) {
        this.capacity = Math.max(4, capacity);
        this.buckets = new Entry[this.capacity];
        this.size = 0;
        this.collisions = 0;
    }

    public int hash(K key) {
        if (key == null) return 0;
        return Math.abs(key.hashCode()) % capacity;
    }

    public void put(K key, V value) {
        int index = hash(key);
        Entry<K, V> head = buckets[index];
        Entry<K, V> curr = head;
        while (curr != null) {
            if ((key == null && curr.key == null) || (key != null && key.equals(curr.key))) {
                curr.value = value;
                return;
            }
            curr = curr.next;
        }
        if (head != null) {
            collisions++;
        }
        Entry<K, V> newEntry = new Entry<>(key, value);
        newEntry.next = head;
        buckets[index] = newEntry;
        size++;
    }

    public V get(K key) {
        int index = hash(key);
        Entry<K, V> curr = buckets[index];
        while (curr != null) {
            if ((key == null && curr.key == null) || (key != null && key.equals(curr.key))) {
                return curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    public boolean remove(K key) {
        int index = hash(key);
        Entry<K, V> curr = buckets[index];
        Entry<K, V> prev = null;
        while (curr != null) {
            if ((key == null && curr.key == null) || (key != null && key.equals(curr.key))) {
                if (prev == null) {
                    buckets[index] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public int size() { return size; }
    public int getCapacity() { return capacity; }
    public int getCollisions() { return collisions; }

    public List<List<String>> getBucketsSnapshot() {
        List<List<String>> snapshot = new ArrayList<>();
        for (int i = 0; i < capacity; i++) {
            List<String> chain = new ArrayList<>();
            Entry<K, V> curr = buckets[i];
            while (curr != null) {
                chain.add(String.valueOf(curr.key));
                curr = curr.next;
            }
            snapshot.add(chain);
        }
        return snapshot;
    }
}
