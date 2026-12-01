import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class DoublyLinkedListTest {

    @org.junit.jupiter.api.Test
    void add() {
        DoublyLinkedList dll = new DoublyLinkedList();
        dll.add(0); //0
        dll.add(1); // 1
        dll.add(2); // 2
        dll.add(33); // 3
        dll.add(44); // 4
        dll.add(55); // 5
        assertEquals(6,dll.size());
        dll.add(2,100);
        assertEquals("dd",dll.toString());
        assertEquals(" 1 ",dll.toString());
        //assertEquals(33,dll.getCurr(1)); //problem is in add
        dll.remove(4);
        assertEquals(" 1 ",dll.toString());
        assertEquals(5,dll.size());
        //assertEquals(4,dll.getbackward(3));

    }

    @org.junit.jupiter.api.Test
    void testAdd() {
    }

    @org.junit.jupiter.api.Test
    void remove() {
    }

    @org.junit.jupiter.api.Test
    void size() {
    }
}