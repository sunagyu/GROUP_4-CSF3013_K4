// File: InsertionSort.java
CLASS InsertionSort:
  FUNCTION sortByTitle(arr):
    IF arr == NULL OR LENGTH(arr) <= 1 THEN RETURN
    FOR i <- 1 TO LENGTH(arr) - 1 DO
      key <- arr[i]; j <- i - 1
      WHILE j >= 0 AND CompareIgnoreCase(arr[j].getTitle(), key.getTitle()) > 0 DO
        arr[j + 1] <- arr[j]; j <- j - 1
      END WHILE
      arr[j + 1] <- key
    END FOR
  END FUNCTION
END CLASS

// File: QuickSort.java
CLASS QuickSort:
  FUNCTION sortByTitle(arr, low, high):
    IF arr == NULL OR LENGTH(arr) <= 1 THEN RETURN
    IF low < high THEN
      pi <- Partition(arr, low, high)
      sortByTitle(arr, low, pi - 1)
      sortByTitle(arr, pi + 1, high)
    END IF
  END FUNCTION

  FUNCTION Partition(arr, low, high) -> INT:
    pivot <- arr[high]; i <- low - 1
    FOR j <- low TO high - 1 DO
      IF CompareIgnoreCase(arr[j].getTitle(), pivot.getTitle()) <= 0 THEN
        i <- i + 1; SortingAndSearching.swap(arr, i, j)
      END IF
    END FOR
    SortingAndSearching.swap(arr, i + 1, high)
    RETURN i + 1
  END FUNCTION
END CLASS

// File: SortingAndSearching.java
CLASS SortingAndSearching:
  FUNCTION copyBooks(original) -> ARRAY<Book>:
    IF original == NULL THEN RETURN NEW Book[0]
    Copy references into new array of same length; RETURN copy
  END FUNCTION

  FUNCTION swap(arr, i, j):
    temp <- arr[i]; arr[i] <- arr[j]; arr[j] <- temp
  END FUNCTION

  FUNCTION insertionSortByTitle(arr): InsertionSort.sortByTitle(arr)
  FUNCTION quickSortByTitle(arr, low, high): QuickSort.sortByTitle(arr, low, high)

  FUNCTION binarySearchByTitle(arr, targetTitle) -> INT:
    Validate arr non-empty and targetTitle non-blank; ELSE RETURN -1
    l <- 0; r <- LENGTH(arr) - 1; cleanTarget <- TRIM(targetTitle)
    WHILE l <= r DO
      m <- l + (r - l) / 2
      cmp <- CompareIgnoreCase(arr[m].getTitle(), cleanTarget)
      IF cmp == 0 THEN RETURN m
      IF cmp < 0 THEN l <- m + 1 ELSE r <- m - 1
    END WHILE
    RETURN -1
  END FUNCTION

  FUNCTION binarySearchAllByTitle(arr, query) -> LIST<Book>:
    results <- EMPTY LIST
    Validate arr non-empty and query non-blank; ELSE RETURN results
    prefix <- LOWERCASE(TRIM(query)); l <- 0; r <- LENGTH(arr) - 1; foundIndex <- -1
    WHILE l <= r DO
      m <- l + (r - l) / 2; titleLower <- LOWERCASE(arr[m].getTitle())
      IF StartsWith(titleLower, prefix) THEN foundIndex <- m; BREAK
      ELSE IF titleLower < prefix THEN l <- m + 1 ELSE r <- m - 1
    END WHILE
    IF foundIndex != -1 THEN
      Expand left while prefix matches, then append matching items from leftPtr + 1 rightward
    END IF
    RETURN results
  END FUNCTION
END CLASS
