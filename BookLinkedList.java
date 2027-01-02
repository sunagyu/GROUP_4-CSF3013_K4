public class BookLinkedList {

    // Inner Node (Book book, Node next)
    private static class Node {
        Book book;
        Node next;

        Node(Book book) {
            this.book = book;
            this.next = null;
        }
    }

    private Node head;
    private int size;

    public BookLinkedList() {
        this.head = null;
        this.size = 0;
    }

    // O(1) Head Insertion
    public void add(Book book) {
        if (book == null) {
            return;
        }
        Node newNode = new Node(book);
        newNode.next = head;
        head = newNode;
        size++;
    }

    // O(n) Linear Search + Unlink by bookId
    public boolean removeById(int bookId) {
        if (head == null) {
            return false;
        }

        if (head.book.getBookId() == bookId) {
            head = head.next;
            size--;
            return true;
        }

        Node current = head;
        while (current.next != null) {
            if (current.next.book.getBookId() == bookId) {
                current.next = current.next.next;
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // O(n) Traversal to display all stored books
    public void displayAll() {
        if (head == null) {
            System.out.println("Inventory Linked List is currently empty.");
            return;
        }

        Node temp = head;
        int count = 1;
        while (temp != null) {
            System.out.println(count + ". " + temp.book);
            temp = temp.next;
            count++;
        }
    }

    // Exports current records to a contiguous Book[] array
    public Book[] toArray() {
        Book[] arr = new Book[size];
        Node temp = head;
        int index = 0;
        while (temp != null) {
            arr[index++] = temp.book;
            temp = temp.next;
        }
        return arr;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }
}