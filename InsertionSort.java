public class InsertionSort {

    // Sorts Book[] in ascending order (A-Z) by title
    public static void sortByTitle(Book[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }

        int n = arr.length;
        for (int i = 1; i < n; ++i) {
            Book key = arr[i];
            int j = i - 1;

            // Shift elements of arr[0..i-1] alphabetically greater than key to the right
            while (j >= 0 && arr[j].getTitle().compareToIgnoreCase(key.getTitle()) > 0) {
                arr[j + 1] = arr[j];
                j = j - 1;
            }
            arr[j + 1] = key;
        }
    }
}