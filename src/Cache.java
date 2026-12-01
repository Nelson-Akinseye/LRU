import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;


public class Cache<K,V> implements ICache<K,V>{

    private Map<K,Node<K,V>> map = new HashMap<>();
    private DoublyLinkedList<K,V> dll = new DoublyLinkedList<>();
    private final int capacity;
    private final ReentrantLock lock;
    private final ScheduledExecutorService scheduler;

    public Cache(int capacity) {
        this.capacity = capacity;
        this.lock = new ReentrantLock();
        this.scheduler = Executors.newScheduledThreadPool(2);
    }
    public V get(K key) {
        lock.lock();
        try {
            if (!map.containsKey(key)) {
                return null;
            }

            Node<K, V> node = map.get(key);
            dll.moveToHead(node);
            return node.value;
        } finally {
            lock.unlock();
        }
    }

    public void put(K key, V value) {
        put(key, value, -1, TimeUnit.SECONDS);
    }

    public void put(K key, V value, long ttl, TimeUnit timeUnit) {
        lock.lock();
        try {
            // Case 1: Key exists -> update value & reset recency/TTL
            if (map.containsKey(key)) {
                Node<K, V> existingNode = map.get(key);
                existingNode.value = value;

                cancelExistingTimer(existingNode);
                dll.moveToHead(existingNode);

                if (ttl > 0) {
                    scheduleExpiration(existingNode, ttl, timeUnit);
                }
                return;
            }

            // Case 2: Cache is full -> evict LRU tail node
            if (map.size() >= capacity) {
                Node<K, V> lruNode = dll.removeLast();
                if (lruNode != null) {
                    cancelExistingTimer(lruNode);
                    map.remove(lruNode.key);
                }
            }

            // Case 3: Insert new node
            Node<K, V> newNode = new Node<>(key, value);
            map.put(key, newNode);
            dll.addFirst(newNode);

            if (ttl > 0) {
                scheduleExpiration(newNode, ttl, timeUnit);
            }
        } finally {
            lock.unlock();
        }
    }

    public void remove(K key) {
        lock.lock();
        try {
            if (!map.containsKey(key)) {
                return;
            }

            Node<K, V> node = map.get(key);
            cancelExistingTimer(node);
            dll.remove(node);
            map.remove(key);
        } finally {
            lock.unlock();
        }
    }

    // =========================================================================
    // TTL EXPIRATION SCHEDULER
    // =========================================================================

    private void scheduleExpiration(Node<K, V> node, long ttl, TimeUnit timeUnit) {
        ScheduledFuture<?> task = scheduler.schedule(() -> {
            lock.lock();
            try {
                // Ensure key exists and still references this exact Node instance
                if (map.containsKey(node.key) && map.get(node.key) == node) {
                    dll.remove(node);
                    map.remove(node.key);
                }
            } finally {
                lock.unlock();
            }
        }, ttl, timeUnit);

        node.cleanup = task;
    }

    private void cancelExistingTimer(Node<K, V> node) {
        if (node.cleanup != null && !node.cleanup.isDone()) {
            node.cleanup.cancel(false);
            node.cleanup = null;
        }
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}
