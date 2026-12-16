import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        InventoryManager inventory = new InventoryManager();
        RecommendationService recService = new RecommendationService();
        BorrowingSystem borrowing = new BorrowingSystem(inventory, recService);
        Scanner scanner = new Scanner(System.in);

        // Load sample library data silently so the app starts clean
        seedSampleData(inventory, borrowing, recService);

        boolean running = true;
        while (running) {
            System.out.println("\n+--------------------------------------------------+");
            System.out.println("|              LIBRARY MANAGEMENT SYSTEM           |");
            System.out.println("+--------------------------------------------------+");
            System.out.println("|  1. View Book Catalog                            |");
            System.out.println("|  2. Add a New Book                               |");
            System.out.println("|  3. Remove a Book                                |");
            System.out.println("|  4. Search for a Book                            |");
            System.out.println("|  5. Request to Borrow a Book                     |");
            System.out.println("|  6. Manage Borrowing Queue                       |");
            System.out.println("|  7. Return a Book                                |");
            System.out.println("|  8. Get Personalized Book Recommendations        |");
            System.out.println("|  9. [Project Demo] Compare Sorting Algorithms    |");
            System.out.println("|  0. Exit                                         |");
            System.out.println("+--------------------------------------------------+");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    viewCatalog(scanner, inventory);
                    break;
                case "2":
                    addNewBook(scanner, inventory, recService);
                    break;
                case "3":
                    removeExistingBook(scanner, inventory);
                    break;
                case "4":
                    searchBook(scanner, inventory);
                    break;
                case "5":
                    requestBorrow(scanner, borrowing);
                    break;
                case "6":
                    manageQueue(scanner, borrowing);
                    break;
                case "7":
                    returnBorrowedBook(scanner, borrowing);
                    break;
                case "8":
                    showRecommendations(scanner, recService);
                    break;
                case "9":
                    runSortingDemo(inventory);
                    break;
                case "0":
                    running = false;
                    System.out.println("Thank you for using UMT Library Management System!");
                    break;
                default:
                    System.out.println("Invalid option. Please enter a number between 0 and 9.");
            }
        }
        scanner.close();
    }

    // 1. Clean catalog view with simple human choices
    private static void viewCatalog(Scanner scanner, InventoryManager inventory) {
        System.out.println("\nHow would you like to view the catalog?");
        System.out.println("1. Default Order");
        System.out.println("2. Sorted by Book ID (1 -> 9)");
        System.out.println("3. Sorted Alphabetically by Title (A -> Z)");
        System.out.print("Choice: ");
        String opt = scanner.nextLine().trim();

        System.out.println("\n--- Library Book Catalog ---");
        if (opt.equals("2")) {
            inventory.displayBooksSortedById();
        } else if (opt.equals("3")) {
            Book[] sorted = SortingAndSearching.copyBooks(inventory.getBooksArray());
            SortingAndSearching.quickSortByTitle(sorted, 0, sorted.length - 1);
            SortingAndSearching.displayBooks(sorted);
        } else {
            inventory.displayAllBooks();
        }
    }

    // 2. Add a book
    private static void addNewBook(Scanner scanner, InventoryManager inventory, RecommendationService recService) {
        System.out.println("\n--- Add a New Book ---");
        int id = readInt(scanner, "Book ID (e.g., 106): ");
        if (id <= 0) {
            System.out.println("Please enter a valid positive number for Book ID.");
            return;
        }
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        System.out.print("Category: ");
        String category = scanner.nextLine();

        if (inventory.addBook(id, title, author, category)) {
            Book added = inventory.searchBookById(id);
            recService.registerBook(added);
            System.out.println("Book added successfully: " + added);
        }
    }

    // 3. Remove a book
    private static void removeExistingBook(Scanner scanner, InventoryManager inventory) {
        System.out.println("\n--- Remove a Book ---");
        int id = readInt(scanner, "Enter Book ID to remove: ");
        if (inventory.removeBook(id)) {
            System.out.println("Book ID " + id + " has been removed from the library.");
        }
    }

    // 4. Unified smart search (auto-detects Book ID vs Title/Prefix!)
    private static void searchBook(Scanner scanner, InventoryManager inventory) {
        System.out.println("\n--- Search Book ---");
        System.out.print("Enter Book ID or Title (e.g., 101 or The): ");
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            System.out.println("Search input cannot be empty.");
            return;
        }

        if (input.matches("\\d+")) {
            int id = Integer.parseInt(input);
            Book found = inventory.searchBookById(id);
            if (found != null) {
                System.out.println("Found: " + found);
            } else {
                System.out.println("No book found with ID " + id + ".");
            }
            return;
        }

        // Automatically sort copy before running Binary Search behind the scenes
        Book[] sorted = SortingAndSearching.copyBooks(inventory.getBooksArray());
        SortingAndSearching.quickSortByTitle(sorted, 0, sorted.length - 1);

        List<Book> matches = SortingAndSearching.binarySearchAllByTitle(sorted, input);
        if (!matches.isEmpty()) {
            System.out.println("Found " + matches.size() + " matching book(s):");
            for (int i = 0; i < matches.size(); i++) {
                System.out.println((i + 1) + ". " + matches.get(i));
            }
        } else {
            System.out.println("No book found starting with \"" + input + "\".");
        }
    }

    // 5. Request to borrow
    private static void requestBorrow(Scanner scanner, BorrowingSystem borrowing) {
        System.out.println("\n--- Request to Borrow a Book ---");
        System.out.print("Member Name: ");
        String name = scanner.nextLine();
        int bookId = readInt(scanner, "Book ID to borrow: ");
        borrowing.enqueueRequest(name, bookId);
    }

    // 6. Manage FIFO queue
    private static void manageQueue(Scanner scanner, BorrowingSystem borrowing) {
        System.out.println("\n--- Borrowing Request Queue ---");
        borrowing.displayPendingRequests();
        System.out.print("\nProcess the next request in line now? (y/n): ");
        String ans = scanner.nextLine().trim();
        if (ans.equalsIgnoreCase("y")) {
            borrowing.processNextRequest();
        }
    }

    // 7. Return a book
    private static void returnBorrowedBook(Scanner scanner, BorrowingSystem borrowing) {
        System.out.println("\n--- Return a Book ---");
        int bookId = readInt(scanner, "Enter Book ID being returned: ");
        borrowing.returnBook(bookId);
    }

    // 8. Recommendations
    private static void showRecommendations(Scanner scanner, RecommendationService recService) {
        System.out.println("\n--- Personalized Book Recommendations ---");
        System.out.print("Enter Member ID (e.g., U1): ");
        String userId = scanner.nextLine().trim().toUpperCase();

        List<GraphNode> recs = recService.recommendBooksBFS(userId, 5);
        if (recs.isEmpty()) {
            System.out.println("No new recommendations available for \"" + userId + "\" yet.");
        } else {
            System.out.println("Recommended books for " + userId + ":");
            for (int i = 0; i < recs.size(); i++) {
                System.out.println((i + 1) + ". " + recs.get(i).getName());
            }
        }
    }

    // 9. One-click Demo (proves Insertion Sort vs Quick Sort on identical input)
    private static void runSortingDemo(InventoryManager inventory) {
        Book[] original = inventory.getBooksArray();
        if (original.length == 0) {
            System.out.println("Catalog is empty.");
            return;
        }

        System.out.println("\n=== DEMO: INSERTION SORT VS QUICK SORT (BY TITLE) ===");
        System.out.println("\n[Input] Unsorted Catalog:");
        SortingAndSearching.displayBooks(original);

        Book[] insertionResult = SortingAndSearching.copyBooks(original);
        Book[] quickResult = SortingAndSearching.copyBooks(original);

        long insertionStart = System.currentTimeMillis();
        SortingAndSearching.insertionSortByTitle(insertionResult);
        long insertionTime = System.currentTimeMillis() - insertionStart;

        long quickStart = System.currentTimeMillis();
        SortingAndSearching.quickSortByTitle(quickResult, 0, quickResult.length - 1);
        long quickTime = System.currentTimeMillis() - quickStart;

        System.out.println("\n[Output 1] Insertion Sort Result (" + insertionTime + " ms):");
        SortingAndSearching.displayBooks(insertionResult);

        System.out.println("\n[Output 2] Quick Sort Result (" + quickTime + " ms):");
        SortingAndSearching.displayBooks(quickResult);
    }

    private static int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void seedSampleData(InventoryManager inventory, BorrowingSystem borrowing, RecommendationService recService) {
        inventory.addBook(101, "The Goodbye Cat", "Hiro Arikawa", "Literature");
        inventory.addBook(102, "Morning With My Cat Mii", "Mayumi Inaba", "Literature");
        inventory.addBook(103, "The Cat Who Saved Books", "Sosuke Natsukawa", "Literature");
        inventory.addBook(104, "The Art of Nature", "Takashi Amano", "Photography");
        inventory.addBook(105, "How to Meditate", "Pema Chodron", "Self-Help");

        for (Book b : inventory.getBooksArray()) {
            recService.registerBook(b);
        }

        String u1 = borrowing.getOrCreateMemberId("Haziq");
        recService.recordBorrowing(u1, "Haziq", inventory.searchBookById(101));

        // Preload 3 sample requests in the FIFO queue
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(new java.io.OutputStream() {
            public void write(int b) {}
        }));
        borrowing.enqueueRequest("Haziq", 103);
        System.setOut(originalOut);
    }
}