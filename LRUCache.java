package lrucache;

public class LRUCache<K, V> implements Cache<K, V> {
    private int capacity;
    private DoublyLinkedList<K, V> doublyLinkedList;
    public LRUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0!");
        }
        this.capacity = capacity;
        this.doublyLinkedList = new DoublyLinkedList<K, V>();
    }
    public V get(K key) {
        if (key == null) {
            throw new NullPointerException("Null keys not allowed");
        }
        if (doublyLinkedList.containsKey(key)) {
            V value = doublyLinkedList.getNodeValue(key);
            doublyLinkedList.removeNode(key);
            doublyLinkedList.addHead(key, value);
            return value;
        }
        return null;
    }
    public void put(K key, V value) {
        if (key == null || value == null) {
            throw new NullPointerException("Null keys/values not allowed");
        }
        if (doublyLinkedList.containsKey(key)) {
            doublyLinkedList.removeNode(key);
        }
        doublyLinkedList.addHead(key, value);
        if (doublyLinkedList.getSize() > capacity) {
            doublyLinkedList.removeTail();
        }
    }
    public int size() {
        return doublyLinkedList.getSize();
    }
}

// (next) tail -> node -> node -> head
// (prev) tail <- node <- node <- head