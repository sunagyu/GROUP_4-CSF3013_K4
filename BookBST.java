public class BookBST {

    // BSTNode
    private static class BSTNode {
        Book book;
        BSTNode left;
        BSTNode right;

        BSTNode(Book book) {
            this.book = book;
            this.left = null;
            this.right = null;
        }
    }

    private BSTNode root;

    public BookBST() {
        this.root = null;
    }

    // Insert book ordered by bookId (left < key, right > key)
    public void insert(Book book) {
        if (book == null) {
            return;
        }
        root = insertRec(root, book);
    }

    private BSTNode insertRec(BSTNode node, Book book) {
        if (node == null) {
            return new BSTNode(book);
        }
        if (book.getBookId() < node.book.getBookId()) {
            node.left = insertRec(node.left, book);
        } else if (book.getBookId() > node.book.getBookId()) {
            node.right = insertRec(node.right, book);
        }
        return node;
    }

    // Search book by bookId in O(log n) average time
    public Book searchById(int bookId) {
        return searchRec(root, bookId);
    }

    private Book searchRec(BSTNode node, int bookId) {
        if (node == null) {
            return null;
        }
        if (bookId == node.book.getBookId()) {
            return node.book;
        }
        if (bookId < node.book.getBookId()) {
            return searchRec(node.left, bookId);
        }
        return searchRec(node.right, bookId);
    }

    // Delete book by bookId
    public void deleteById(int bookId) {
        root = deleteRec(root, bookId);
    }

    private BSTNode deleteRec(BSTNode node, int bookId) {
        if (node == null) {
            return null;
        }

        if (bookId < node.book.getBookId()) {
            node.left = deleteRec(node.left, bookId);
        } else if (bookId > node.book.getBookId()) {
            node.right = deleteRec(node.right, bookId);
        } else {
            // Node with only one child or no child
            if (node.left == null) {
                return node.right;
            } else if (node.right == null) {
                return node.left;
            }

            // Node with two children: get in-order successor (smallest in right subtree)
            BSTNode successor = minValueNode(node.right);
            node.book = successor.book;
            node.right = deleteRec(node.right, successor.book.getBookId());
        }
        return node;
    }

    private BSTNode minValueNode(BSTNode node) {
        BSTNode current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    // In-order traversal displays books sorted ascending by bookId
    public void inOrderTraversal() {
        if (root == null) {
            System.out.println("Inventory BST is currently empty.");
            return;
        }
        inOrderRec(root);
    }

    private void inOrderRec(BSTNode node) {
        if (node != null) {
            inOrderRec(node.left);
            System.out.println(" - " + node.book);
            inOrderRec(node.right);
        }
    }
}