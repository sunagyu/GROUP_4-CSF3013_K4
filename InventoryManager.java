public class InventoryManager {
    private BookLinkedList linkedList;
    private BookBST bst;

    public InventoryManager() {
        this.linkedList = new BookLinkedList();
        this.bst = new BookBST();
    }

    // Adds a validated Book object to BOTH BookBST and BookLinkedList
    public boolean addBook(int bookId, String title, String author, String category) {
        if (bookId <= 0) {
            System.out.println("[Validation Error] Book ID must be greater than 0.");
            return false;
        }
        if (isBlank(title) || isBlank(author) || isBlank(category)) {
            System.out.println("[Validation Error] Title, author, and category cannot be blank.");
            return false;
        }
        if (bst.searchById(bookId) != null) {
            System.out.println("[Duplicate Error] Book ID " + bookId + " already exists.");
            return false;
        }

        Book newBook = new Book(bookId, title.trim(), author.trim(), category.trim());
        bst.insert(newBook);
        linkedList.add(newBook);
        return true;
    }

    // Removes book from BOTH BookBST and BookLinkedList so records stay synced
    public boolean removeBook(int bookId) {
        if (bookId <= 0) {
            System.out.println("[Validation Error] Book ID must be greater than 0.");
            return false;
        }
        Book existing = bst.searchById(bookId);
        if (existing == null) {
            System.out.println("[Not Found] Book ID " + bookId + " does not exist.");
            return false;
        }

        bst.deleteById(bookId);
        linkedList.removeById(bookId);
        return true;
    }

    public Book searchBookById(int bookId) {
        if (bookId <= 0) {
            return null;
        }
        return bst.searchById(bookId);
    }

    public void displayAllBooks() {
        linkedList.displayAll();
    }

    public void displayBooksSortedById() {
        bst.inOrderTraversal();
    }

    public boolean isBookAvailable(int bookId) {
        Book book = searchBookById(bookId);
        return book != null && book.isAvailable();
    }

    // Shared Book reference updates availability across both Linked List and BST
    public boolean setBookAvailability(int bookId, boolean available) {
        Book book = searchBookById(bookId);
        if (book == null) {
            return false;
        }
        book.setAvailable(available);
        return true;
    }

    public Book[] getBooksArray() {
        return linkedList.toArray();
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}