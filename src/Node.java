import java.util.concurrent.ScheduledFuture;

public class Node <K, T>{
        Node<K,T> next;
        Node<K,T> prev;
        T value;
        K key;
        ScheduledFuture<?> cleanup;
        public Node(K key, T val){
            this.value = val;
            this.key = key;
        }
}
