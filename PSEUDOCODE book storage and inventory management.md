  FUNCTION AddBook(bookId, title, author, category) -> BOOLEAN: 
    IF bookId <= 0 OR IsBlank(title) OR IsBlank(author) OR IsBlank(category) THEN 
        PRINT "Error: Invalid book details. ID must be positive and fields non-empty." 
        RETURN FALSE 
    END IF 
    IF SearchBookInBST(bstRoot, bookId) != NULL THEN 
        PRINT "Error: Book ID " + bookId + " already exists." 
        RETURN FALSE 
    END IF 
    newBook <- NEW Book(bookId, Trim(title), Trim(author), Trim(category), TRUE) 
    bstRoot  <- InsertIntoBST(bstRoot, newBook) 
    listHead <- InsertIntoLinkedList(listHead, newBook) 
    AddBookToGraph(graph, newBook) 
    RETURN TRUE 
END FUNCTION 
            FUNCTION InsertIntoBST(node, book) -> BSTNode: 
    IF node == NULL THEN 
        RETURN NEW BSTNode(book) 
    END IF 
    IF book.bookId < node.book.bookId THEN 
        node.left <- InsertIntoBST(node.left, book) 
    ELSE IF book.bookId > node.book.bookId THEN 
        node.right <- InsertIntoBST(node.right, book) 
    END IF 
    RETURN node 
END FUNCTION 
FUNCTION InsertIntoLinkedList(head, book) -> ListNode: 
    newNode <- NEW ListNode(book) 
    newNode.next <- head 
    RETURN newNode 
END FUNCTION 
FUNCTION RemoveBook(bookId) -> BOOLEAN: 
    IF bookId <= 0 THEN 
        PRINT "Error: Invalid Book ID." 
        RETURN FALSE 
    END IF 
    targetBook <- SearchBookInBST(bstRoot, bookId) 
    IF targetBook == NULL THEN 
        PRINT "Error: Book ID " + bookId + " not found in inventory." 
        RETURN FALSE 
    END IF 
    bstRoot  <- DeleteFromBST(bstRoot, bookId) 
    listHead <- DeleteFromLinkedList(listHead, bookId) 
    RemoveBookFromGraph(graph, bookId) 
    RETURN TRUE 
END FUNCTION 
FUNCTION DeleteFromBST(node, bookId) -> BSTNode: 
    IF node == NULL THEN 
        RETURN NULL 
    END IF 
    IF bookId < node.book.bookId THEN 
        node.left <- DeleteFromBST(node.left, bookId) 
    ELSE IF bookId > node.book.bookId THEN 
        node.right <- DeleteFromBST(node.right, bookId) 
    ELSE 
        // Case 1 & 2: Zero or one child 
        IF node.left == NULL THEN 
            RETURN node.right 
        END IF 
        IF node.right == NULL THEN 
            RETURN node.left 
        END IF 
// Case 3: Two children -> replace with in-order successor (smallest in right subtree) 
        successor <- FindMinNode(node.right) 
        node.book <- successor.book 
        node.right <- DeleteFromBST(node.right, successor.book.bookId) 
    END IF 
    RETURN node 
END FUNCTION 
FUNCTION FindMinNode(node) -> BSTNode: 
    current <- node 
    WHILE current.left != NULL DO 
        current <- current.left 
    END WHILE 
    RETURN current 
END FUNCTION 
FUNCTION DeleteFromLinkedList(head, bookId) -> ListNode: 
    current <- head 
    prev <- NULL 
    WHILE current != NULL DO 
        IF current.book.bookId == bookId THEN 
            IF prev == NULL THEN 
                head <- current.next 
            ELSE 
             prev.next <- current.next 
            END IF 
            RETURN head 
        END IF 
        prev <- current 
        current <- current.next 
    END WHILE 
    RETURN head 
END FUNCTION 
FUNCTION SearchBookInBST(root, targetId) -> Book: 
    current <- root 
    WHILE current != NULL DO 
        IF targetId == current.book.bookId THEN 
            RETURN current.book 
        ELSE IF targetId < current.book.bookId THEN 
            current <- current.left 
        ELSE 
            current <- current.right 
        END IF 
    END WHILE 
    RETURN NULL 
END FUNCTION  
FUNCTION DisplayAllBooks(head): 
    IF head == NULL THEN 
        PRINT "No books currently stored in inventory." 
        RETURN 
    END IF 
   current <- head 
    WHILE current != NULL DO 
        PRINT current.book.bookId, current.book.title, current.book.author, 
              current.book.category, current.book.isAvailable 
        current <- current.next 
    END WHILE
END FUNCTION 
