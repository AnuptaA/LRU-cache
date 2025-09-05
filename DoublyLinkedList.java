package lrucache;
import java.util.*;

public class DoublyLinkedList<K, V> {
    /* 
     * Allow client to handle edge cases (e.g. attempting to remove a
     * node when none are left).
     * 
     * We use a virtual head and tail to make insertions and removals
     * easier.
     */
    private ListNode<K, V> virtualHead, virtualTail;
    private Map<K, ListNode<K, V>> tracker;
    static class ListNode<K, V>{
        public K key;
        public V value;
        public ListNode<K, V> next, prev;
        public ListNode() {
            this.next = null;
            this.prev = null;
        }
        public ListNode(K key, V value) {
            this.key = key;
            this.value = value;
            this.prev = null;
            this.next = null;
        }
    }
    public DoublyLinkedList() {
        this.virtualHead = new ListNode<K, V>();
        this.virtualTail = new ListNode<K, V>();

        virtualHead.next = virtualTail;
        virtualHead.prev = null;
        
        virtualTail.prev = virtualHead;
        virtualTail.next = null;

        this.tracker = new HashMap<>();
    }
    public void addHead(K key, V value) {
        ListNode<K, V> node = new ListNode<>(key, value);
        ListNode<K, V> first = virtualHead.next;
    
        virtualHead.next = node;
        node.prev = virtualHead;
        node.next = first;
        first.prev = node;
    
        tracker.put(key, node);
    }
    public void addTail(K key, V value) {
        ListNode<K, V> node = new ListNode<K, V>(key, value);
        ListNode<K, V> next = virtualTail.next;
        virtualTail.next = node;
        next.prev = node;
        node.next = next;
        node.prev = virtualTail;
        tracker.put(key, node);
    }
    public V getHead() {
        return virtualHead.prev.value;
    }
    public V getTail() {
        return virtualTail.next.value;
    }
    public V getNodeValue(K key) {
        return tracker.get(key).value;
    }
    public void removeHead() {
        ListNode<K, V> head = virtualHead.prev;
        head.prev.next = virtualHead;
        virtualHead.prev = head.prev;
        tracker.remove(head.key);
        head.next = null;
        head.prev = null;
    }
    public void removeTail() {
        ListNode<K, V> last = virtualTail.prev;
        ListNode<K, V> beforeLast = last.prev;
    
        beforeLast.next = virtualTail;
        virtualTail.prev = beforeLast;
    
        tracker.remove(last.key);
    }
    public boolean containsKey(K key) {
        return tracker.containsKey(key);
    }
    public void removeNode(K key) {
        ListNode<K, V> node = tracker.get(key);
        ListNode<K, V> prev = node.prev, next = node.next;
        prev.next = next;
        next.prev = prev;
        tracker.remove(key);
        node.next = null;
        node.prev = null;
    }
    public boolean isEmpty() {
        return tracker.size() == 0;
    }
    public int getSize() {
        return tracker.size();
    }
}