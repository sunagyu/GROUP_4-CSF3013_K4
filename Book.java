// Represents a book in the library.
public class Book {
    private int bookId;
    private String title;
    private String author;
    private String category;
    private boolean available;

    // Creates a book and marks it as available.
    public Book(int bookId, String title, String author, String category) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.available = true;
    }

    // Returns the book ID.
    public int getBookId() {
        return bookId;
    }

    // Returns the book title.
    public String getTitle() {
        return title;
    }

    // Returns the author name.
    public String getAuthor() {
        return author;
    }

    // Returns the book category.
    public String getCategory() {
        return category;
    }

    // Checks whether the book is available.
    public boolean isAvailable() {
        return available;
    }

    // Updates the book's availability.
    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Displays the book details and status.
    @Override
    public String toString() {
        String status = available ? "Available" : "Borrowed";
        return String.format("[ID: %4d]  \"%-30s\"  by %-20s  | Category: %-15s  | Status: %s",
                bookId, title, author, category, status);
    }
}