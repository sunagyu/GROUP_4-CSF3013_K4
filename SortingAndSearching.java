import java.util.ArrayList;
import java.util.List;

public class SortingAndSearching {

    // Duplicates Book[] so both sorts run on identical unsorted data
    public static Book[] copyBooks(Book[] original) {
        if (original == null) {
            return new Book[0];
        }
        Book[] copy = new Book[original.length];
        for (int i = 0; i < original.length; i++) {
            copy[i] = original[i];
        }
        return copy;
    }

    // Eliminates duplicate swap code across sorting classes
    public static void swap(Book[] arr, int i, int j) {
        Book temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    // Displays a Book[] array cleanly
    public static void displayBooks(Book[] arr) {
        if (arr == null || arr.length == 0) {
            System.out.println("No book records to display.");
            return;
        }
        for (int i = 0; i < arr.length; i++) {
            System.out.println((i + 1) + ". " + arr[i]);
        }
    }

    public static void insertionSortByTitle(Book[] arr) {
        InsertionSort.sortByTitle(arr);
    }

    public static void quickSortByTitle(Book[] arr, int low, int high) {
        QuickSort.sortByTitle(arr, low, high);
    }

    // Binary Search  to find the index of a book by its title (case-insensitive)
    public static int binarySearchByTitle(Book[] arr, String targetTitle) {
        if (arr == null || arr.length == 0 || targetTitle == null || targetTitle.trim().isEmpty()) {
            return -1;
        }

        int l = 0;
        int r = arr.length - 1;
        String cleanTarget = targetTitle.trim();

        while (l <= r) {
            int m = l + (r - l) / 2;
            int cmp = arr[m].getTitle().compareToIgnoreCase(cleanTarget);

            if (cmp == 0) {
                return m;
            }
            if (cmp < 0) {
                l = m + 1;
            } else {
                r = m - 1;
            }
        }
        return -1;
    }

    // Binary Search to find all books whose titles start with the given query (case-insensitive)
    public static List<Book> binarySearchAllByTitle(Book[] arr, String query) {
        List<Book> results = new ArrayList<>();
        if (arr == null || arr.length == 0 || query == null || query.trim().isEmpty()) {
            return results;
        }

        String prefix = query.trim().toLowerCase();
        int l = 0;
        int r = arr.length - 1;
        int foundIndex = -1;

        while (l <= r) {
            int m = l + (r - l) / 2;
            String titleLower = arr[m].getTitle().toLowerCase();

            if (titleLower.startsWith(prefix)) {
                foundIndex = m;
                break;
            } else if (titleLower.compareTo(prefix) < 0) {
                l = m + 1;
            } else {
                r = m - 1;
            }
        }

        if (foundIndex != -1) {
            int leftPtr = foundIndex;
            while (leftPtr >= 0 && arr[leftPtr].getTitle().toLowerCase().startsWith(prefix)) {
                leftPtr--;
            }
            for (int i = leftPtr + 1; i < arr.length && arr[i].getTitle().toLowerCase().startsWith(prefix); i++) {
                results.add(arr[i]);
            }
        }

        return results;
    }
}