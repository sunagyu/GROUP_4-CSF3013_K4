FUNCTION CopyBooks(original) -> ARRAY<Book>: 
    IF original == NULL THEN 
        RETURN EMPTY ARRAY 
    END IF 
    copy <- NEW ARRAY<Book>[LENGTH(original)] 
    FOR i <- 0 TO LENGTH(original) - 1 DO 
        copy[i] <- original[i] 
    END FOR 
    RETURN copy 
END FUNCTION 

 // Sorting Algorithm 1: Insertion Sort (by title ascending A-Z) 
FUNCTION InsertionSortByTitle(arr): 
    IF arr == NULL OR LENGTH(arr) <= 1 THEN 
        RETURN 
    END IF 
    FOR i <- 1 TO LENGTH(arr) - 1 DO 
        key <- arr[i] 
        j <- i - 1 
        WHILE j >= 0 AND CompareIgnoreCase(arr[j].title, key.title) > 0 DO 
            arr[j + 1] <- arr[j] 
            j <- j - 1 
        END WHILE 
        arr[j + 1] <- key 
    END FOR 
END FUNCTION 

 // Sorting Algorithm 2: Quick Sort using Lomuto Partition (by title ascending A-Z) 
FUNCTION QuickSortByTitle(arr, low, high): 
    IF arr == NULL OR LENGTH(arr) <= 1 THEN 
        RETURN 
    END IF 
    IF low < high THEN 
        pi <- Partition(arr, low, high) 
        QuickSortByTitle(arr, low, pi - 1) 
        QuickSortByTitle(arr, pi + 1, high) 
    END IF 
END FUNCTION 
FUNCTION Partition(arr, low, high) -> INTEGER: 
    pivot <- arr[high] 
    i <- low - 1 
    FOR j <- low TO high - 1 DO 
        IF CompareIgnoreCase(arr[j].title, pivot.title) <= 0 THEN 
            i <- i + 1 
            Swap(arr, i, j) 
        END IF 
    END FOR 
    Swap(arr, i + 1, high) 
    RETURN i + 1 
END FUNCTION 

// Binary Search on a sorted sequential array (Precondition: sorted by title ascending) 
FUNCTION BinarySearchByTitle(sortedBooks, targetTitle) -> INTEGER: 
    IF sortedBooks == NULL OR LENGTH(sortedBooks) == 0 OR IsBlank(targetTitle) THEN 
        RETURN -1 
    END IF 
    l <- 0 
    r <- LENGTH(sortedBooks) - 1 
    cleanTarget <- Trim(targetTitle) 
    WHILE l <= r DO 
        m <- l + ((r - l) DIV 2) 
        cmp <- CompareIgnoreCase(sortedBooks[m].title, cleanTarget) 
        IF cmp == 0 THEN 
            RETURN m 
        ELSE IF cmp < 0 THEN 
            l <- m + 1 
        ELSE 
            r <- m - 1 
        END IF 
    END WHILE 
    RETURN -1 
END FUNCTION 

// Prefix Binary Search returning all matching titles 

FUNCTION BinarySearchAllByTitle(sortedBooks, query) -> LIST<Book>: 
    results <- EMPTY LIST 
    IF sortedBooks == NULL OR LENGTH(sortedBooks) == 0 OR IsBlank(query) THEN 
        RETURN results 
    END IF 
    prefix <- LowerCase(Trim(query)) 
    l <- 0 
    r <- LENGTH(sortedBooks) - 1 
    foundIndex <- -1 
    WHILE l <= r DO 
        m <- l + ((r - l) DIV 2) 
        titleLower <- LowerCase(sortedBooks[m].title) 
        IF StartsWith(titleLower, prefix) THEN 
            foundIndex <- m 
            BREAK 
        ELSE IF titleLower < prefix THEN 
            l <- m + 1 
        ELSE 
            r <- m - 1 
        END IF 
    END WHILE 
    IF foundIndex != -1 THEN 
        leftPtr <- foundIndex 
        WHILE leftPtr >= 0 AND StartsWith(LowerCase(sortedBooks[leftPtr].title), prefix) DO 
            leftPtr <- leftPtr - 1 
        END WHILE 
        FOR i <- leftPtr + 1 TO LENGTH(sortedBooks) - 1 DO 
            IF NOT StartsWith(LowerCase(sortedBooks[i].title), prefix) THEN 
                BREAK 
            END IF 
            APPEND sortedBooks[i] TO results 
        END FOR 
    END IF 
    RETURN results 
END FUNCTION