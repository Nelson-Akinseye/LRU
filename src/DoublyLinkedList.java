public class DoublyLinkedList<K, V> {
    private Node<K, V> head = null;
    private Node<K, V> tail = null;

    /**
     * Inserts a node at the absolute front of the list.
     */
    public void addFirst(Node<K, V> node) {
        if (node == null) return;

        // Reset node's pointers
        node.prev = null;
        node.next = head;

        if (head == null) {
            // Case 1: List was empty
            head = node;
            tail = node;
        } else {
            // Case 2: List had at least one element
            head.prev = node;
            head = node;
        }
    }

    /**
     * Unhooks an arbitrary node from anywhere in the list.
     */
    public void remove(Node<K, V> node) {
        if (node == null || head == null) return;

        // Update the previous node's forward link (or move HEAD)
        if (node.prev != null) {
            node.prev.next = node.next;
        } else {
            head = node.next; // Node was HEAD
        }

        // Update the next node's backward link (or move TAIL)
        if (node.next != null) {
            node.next.prev = node.prev;
        } else {
            tail = node.prev; // Node was TAIL
        }

        // Clean up detached node references
        node.prev = null;
        node.next = null;
    }

    /**
     * Moves an existing node to the HEAD position.
     */
    public void moveToHead(Node<K, V> node) {
        if (node == null || node == head) return; // Already at head
        remove(node);
        addFirst(node);
    }

    /**
     * Removes and returns the LRU node sitting at the TAIL.
     */
    public Node<K, V> removeLast() {
        if (tail == null) return null; // Empty list

        Node<K, V> lruNode = tail;
        remove(lruNode);
        return lruNode;
    }
}