LibraryManagementSystem:
  inventory <- NEW InventoryManager()
  recService <- NEW RecommendationService()
  borrowing <- NEW BorrowingSystem(inventory, recService)
  scanner <- NEW Scanner(SYSTEM_IN)

  SeedSampleData(inventory, borrowing, recService)
  running <- TRUE

  WHILE running == TRUE DO
    DisplayMenu()
    choice <- TRIM(scanner.nextLine())
     SWITCH choice:
      CASE "1": ViewCatalog(scanner, inventory)
      CASE "2": AddNewBook(scanner, inventory, recService)
      CASE "3": RemoveExistingBook(scanner, inventory)
      CASE "4": SearchBook(scanner, inventory)
      CASE "5": RequestBorrow(scanner, borrowing)
      CASE "6": ManageQueue(scanner, borrowing)
      CASE "7": ReturnBorrowedBook(scanner, borrowing)
      CASE "8": ShowRecommendations(scanner, recService)
      CASE "9": RunSortingDemo(inventory)
      CASE "0":
        running <- FALSE
        PRINT "Thank you for using UMT Library Management System!"
      DEFAULT:
        PRINT "Invalid option. Please enter a number between 0 and 9."
    END SWITCH
  END WHILE
  scanner.close()
END MAIN

FUNCTION ViewCatalog(scanner, inventory):
  PRINT menu for (1) Default Order, (2) Sorted by Book ID, (3) Sorted by Title A-Z
  opt <- TRIM(scanner.nextLine())
  IF opt == "2" THEN
    inventory.displayBooksSortedById()
  ELSE IF opt == "3" THEN
    sorted <- SortingAndSearching.copyBooks(inventory.getBooksArray())
    SortingAndSearching.quickSortByTitle(sorted, 0, LENGTH(sorted) - 1)
    SortingAndSearching.displayBooks(sorted)
  ELSE
    inventory.displayAllBooks()
  END IF
END FUNCTION

FUNCTION AddNewBook(scanner, inventory, recService):
  id <- ReadInt(scanner, "Book ID")
  IF id <= 0 THEN RETURN
  Read title, author, category
  IF inventory.addBook(id, title, author, category) == TRUE THEN
    added <- inventory.searchBookById(id)
    recService.registerBook(added)
    PRINT "Book added successfully: " + added
  END IF
END FUNCTION

FUNCTION RemoveExistingBook(scanner, inventory):
  id <- ReadInt(scanner, "Enter Book ID to remove")
  IF inventory.removeBook(id) == TRUE THEN
    PRINT "Book ID " + id + " has been removed from the library."
  END IF
END FUNCTION

FUNCTION SearchBook(scanner, inventory):
  input <- TRIM(scanner.nextLine())
  IF IsEmpty(input) THEN RETURN
  IF MatchesDigitsOnly(input) THEN
    id <- ParseInt(input)
    found <- inventory.searchBookById(id)
    PRINT found OR "No book found with ID " + id
    RETURN
  END IF
  sorted <- SortingAndSearching.copyBooks(inventory.getBooksArray())
  SortingAndSearching.quickSortByTitle(sorted, 0, LENGTH(sorted) - 1)
  matches <- SortingAndSearching.binarySearchAllByTitle(sorted, input)
  PRINT matches (or not-found message)
END FUNCTION

FUNCTION RequestBorrow(scanner, borrowing):
  Read name, bookId
  borrowing.enqueueRequest(name, bookId)
END FUNCTION

FUNCTION ManageQueue(scanner, borrowing):
  borrowing.displayPendingRequests()
  IF TRIM(scanner.nextLine()) EQUALS_IGNORE_CASE "y" THEN
    borrowing.processNextRequest()
  END IF
END FUNCTION

FUNCTION ReturnBorrowedBook(scanner, borrowing):
  id <- ReadInt(scanner, "Enter Book ID being returned")
  borrowing.returnBook(id)
END FUNCTION

FUNCTION ShowRecommendations(scanner, recService):
  userId <- UPPERCASE(TRIM(scanner.nextLine()))
  recs <- recService.recommendBooksBFS(userId, 5)
  PRINT recs (or empty message)
END FUNCTION

FUNCTION RunSortingDemo(inventory):
  original <- inventory.getBooksArray()
  IF LENGTH(original) == 0 THEN RETURN
  insertionResult <- SortingAndSearching.copyBooks(original)
  quickResult <- SortingAndSearching.copyBooks(original)
  Measure and run SortingAndSearching.insertionSortByTitle(insertionResult)
  Measure and run SortingAndSearching.quickSortByTitle(quickResult, 0, LENGTH(quickResult) - 1)
  Display both outputs and elapsed ms
END FUNCTION
