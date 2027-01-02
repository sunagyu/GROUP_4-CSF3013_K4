  // File: Book.java 

CLASS Book: 
  FIELDS: bookId (INT), title (STRING), author (STRING), category (STRING), available (BOOLEAN) 
  CONSTRUCTOR Book(bookId, title, author, category): 
    set fields; available <- TRUE 
  END CONSTRUCTOR 
  
  GETTERS/SETTERS: getBookId(), getTitle(), getAuthor(), getCategory(), isAvailable(), setAvailable(val) 
END CLASS 
  
// File: BookLinkedList.java 
CLASS BookLinkedList: 
  NODE: book (Book), next (Node) 
  FIELDS: head (Node), size (INT) 
  
  FUNCTION add(book): // O(1) head insert 
    IF book == NULL THEN RETURN 
    newNode <- NEW Node(book) 
    newNode.next <- head 
    head <- newNode 
    size <- size + 1 
  END FUNCTION 

  FUNCTION removeById(bookId): // O(n) 
    IF head == NULL THEN RETURN FALSE 
    IF head.book.getBookId() == bookId THEN 
      head <- head.next; size <- size - 1; RETURN TRUE 
    END IF 
    current <- head 
    WHILE current.next != NULL DO 
      IF current.next.book.getBookId() == bookId THEN 
        current.next <- current.next.next; size <- size - 1; RETURN TRUE 
      END IF 
      current <- current.next 
    END WHILE 
    RETURN FALSE 
  END FUNCTION 

  FUNCTION displayAll(): 
    IF head == NULL THEN PRINT empty message; RETURN 
    Traverse from head to NULL and print each Book 
  END FUNCTION 

  FUNCTION toArray() -> ARRAY<Book>: 
    Copy book references into arr[0..size-1]; RETURN arr 
  END FUNCTION 
END CLASS 

// File: BookBST.java 

CLASS BookBST: 
  NODE: book (Book), left (BSTNode), right (BSTNode) 
  FIELD: root (BSTNode) 
  FUNCTION insert(book): root <- InsertRec(root, book) 
  FUNCTION searchById(bookId) -> Book: RETURN SearchRec(root, bookId) 
  FUNCTION deleteById(bookId): root <- DeleteRec(root, bookId) 

  FUNCTION DeleteRec(node, bookId) -> BSTNode: 
    IF node == NULL THEN RETURN NULL 
    IF bookId < node.book.getBookId() THEN node.left <- DeleteRec(node.left, bookId) 
    ELSE IF bookId > node.book.getBookId() THEN node.right <- DeleteRec(node.right, bookId) 
    ELSE 
      IF node.left == NULL THEN RETURN node.right 
      IF node.right == NULL THEN RETURN node.left 
      successor <- MinValueNode(node.right) 
      node.book <- successor.book 
      node.right <- DeleteRec(node.right, successor.book.getBookId()) 
    END IF 
    RETURN node 
  END FUNCTION 

  FUNCTION inOrderTraversal(): 
    IF root == NULL THEN PRINT empty message; RETURN 
    InOrderRec(root) // left -> print book -> right 
  END FUNCTION 
END CLASS  

// File: InventoryManager.java 
CLASS InventoryManager: 
  FIELDS: linkedList (BookLinkedList), bst (BookBST) 

  FUNCTION addBook(bookId, title, author, category) -> BOOLEAN: 
    Validate bookId > 0, non-blank title/author/category, and bst.searchById(bookId) == NULL 
    newBook <- NEW Book(bookId, TRIM(title), TRIM(author), TRIM(category)) 
    bst.insert(newBook) 
    linkedList.add(newBook) 
    RETURN TRUE 
  END FUNCTION 

  FUNCTION removeBook(bookId) -> BOOLEAN: 
    Validate bookId > 0 and bst.searchById(bookId) != NULL 
    bst.deleteById(bookId) 
    linkedList.removeById(bookId) 
    RETURN TRUE 
  END FUNCTION 

  FUNCTION isBookAvailable(bookId) -> BOOLEAN: 
    book <- searchBookById(bookId) 
    RETURN (book != NULL) AND book.isAvailable() 
  END FUNCTION 
  
  FUNCTION setBookAvailability(bookId, available) -> BOOLEAN: 
    book <- searchBookById(bookId) 
    IF book == NULL THEN RETURN FALSE 
    book.setAvailable(available) 
    RETURN TRUE 
  END FUNCTION 
  
  FUNCTION getBooksArray() -> ARRAY<Book>: RETURN linkedList.toArray() 
END CLASS
END FUNCTION 
