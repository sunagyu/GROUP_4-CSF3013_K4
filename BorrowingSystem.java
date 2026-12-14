import java.util.LinkedHashMap;
import java.util.Map;

// Manages borrowing requests using a FIFO queue.
public class BorrowingSystem {

    // Stores one borrowing request in the queue.
    private static class BorrowRequest {
        String userId;
        String userName;
        int bookId;
        BorrowRequest next;

        BorrowRequest(String userId, String userName, int bookId) {
            this.userId = userId;
            this.userName = userName;
            this.bookId = bookId;
            this.next = null;
        }
    }

    private BorrowRequest front;
    private BorrowRequest rear;
    private int queueSize;
    private int nextUserNumber;
    private InventoryManager inventoryManager;
    private RecommendationService recommendationService;
    private Map<String, String> nameToIdMap;

    public BorrowingSystem(InventoryManager inventoryManager, RecommendationService recommendationService) {
        this.front = null;
        this.rear = null;
        this.queueSize = 0;
        this.nextUserNumber = 1;
        this.inventoryManager = inventoryManager;
        this.recommendationService = recommendationService;
        this.nameToIdMap = new LinkedHashMap<>();
    }

    public String getOrCreateMemberId(String userName) {
        String cleanName = userName.trim();
        String key = cleanName.toLowerCase();

        if (nameToIdMap.containsKey(key)) {
            return nameToIdMap.get(key);
        }

        String generatedId = "U" + nextUserNumber++;
        nameToIdMap.put(key, generatedId);
        return generatedId;
    }

    public boolean enqueueRequest(String userName, int bookId) {
        if (userName == null || userName.trim().isEmpty()) {
            System.out.println("[Validation Error] Member Name cannot be blank.");
            return false;
        }

        String cleanName = userName.trim();
        if (!cleanName.matches("[a-zA-Z ]+")) {
            System.out.println("[Validation Error] Member Name must contain letters (alphabets) only.");
            return false;
        }

        Book targetBook = inventoryManager.searchBookById(bookId);
        if (targetBook == null) {
            System.out.println("[Invalid Request] Book ID " + bookId + " does not exist in inventory.");
            return false;
        }

        boolean isNewMember = !nameToIdMap.containsKey(cleanName.toLowerCase());
        String userId = getOrCreateMemberId(cleanName);

        BorrowRequest check = front;
        while (check != null) {
            if (check.userId.equals(userId) && check.bookId == bookId) {
                System.out.println("[Duplicate Request] " + cleanName + " (" + userId
                        + ") already has a pending request for \"" + targetBook.getTitle() + "\".");
                return false;
            }
            check = check.next;
        }

        BorrowRequest newReq = new BorrowRequest(userId, cleanName, bookId);
        if (rear == null) {
            front = rear = newReq;
        } else {
            rear.next = newReq;
            rear = newReq;
        }
        queueSize++;

        if (isNewMember) {
            System.out.println("[New Member Registered] " + cleanName + " assigned ID: " + userId);
        }

        if (!targetBook.isAvailable()) {
            System.out.println("[Queued - Currently Unavailable] Request for \"" + targetBook.getTitle()
                    + "\" by " + cleanName + " (" + userId + ") added to FIFO queue (Position #" + queueSize + ").");
        } else {
            System.out.println("[Enqueued] Request for \"" + targetBook.getTitle()
                    + "\" by " + cleanName + " (" + userId + ") added to FIFO queue (Position #" + queueSize
                    + "). Approve in Option 6 to complete loan.");
        }
        return true;
    }

    public void processNextRequest() {
        if (front == null) {
            System.out.println("[Empty Queue] No pending borrowing requests to process.");
            return;
        }

        BorrowRequest currentReq = front;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        queueSize--;

        Book book = inventoryManager.searchBookById(currentReq.bookId);
        if (book == null) {
            System.out.println("[Request Rejected] Book ID " + currentReq.bookId + " is no longer in inventory.");
            return;
        }

        if (!book.isAvailable()) {
            System.out.println("[Cannot Fulfill Yet] Book \"" + book.getTitle() + "\" (ID: " + book.getBookId()
                    + ") requested by " + currentReq.userName + " (" + currentReq.userId
                    + ") is currently borrowed/unavailable.");
            return;
        }

        inventoryManager.setBookAvailability(book.getBookId(), false);
        if (recommendationService != null) {
            recommendationService.recordBorrowing(currentReq.userId, currentReq.userName, book);
        }

        System.out.println("[Processed FIFO] Approved loan of \"" + book.getTitle()
                + "\" to " + currentReq.userName + " (" + currentReq.userId + "). Status is now Borrowed.");
    }

    public void displayPendingRequests() {
        if (front == null) {
            System.out.println("Pending Borrowing Queue is empty.");
            return;
        }

        System.out.println("--- Pending Borrowing Requests (Front -> Rear FIFO Order) ---");
        BorrowRequest temp = front;
        int pos = 1;
        while (temp != null) {
            Book b = inventoryManager.searchBookById(temp.bookId);
            String title = (b != null) ? b.getTitle() : "Removed/Unknown Book";
            System.out.printf("%d. Member: %s (%s) | Book ID: %d (\"%s\")%n",
                    pos++, temp.userName, temp.userId, temp.bookId, title);
            temp = temp.next;
        }
    }

    public boolean returnBook(int bookId) {
        Book book = inventoryManager.searchBookById(bookId);
        if (book == null) {
            System.out.println("[Invalid Return] Book ID " + bookId + " does not exist.");
            return false;
        }
        if (book.isAvailable()) {
            System.out.println("[Invalid Return] Book \"" + book.getTitle() + "\" is already marked Available.");
            return false;
        }

        inventoryManager.setBookAvailability(bookId, true);
        System.out.println("[Returned] \"" + book.getTitle() + "\" (ID: " + bookId + ") is now Available.");
        return true;
    }
}