public class QuickSort {

    // Sorts Book[] in ascending order (A-Z) by title using Lomuto partition
    public static void sortByTitle(Book[] arr, int low, int high) {
        if (arr == null || arr.length <= 1) {
            return;
        }

        if (low < high) {
            int pi = partition(arr, low, high);
            sortByTitle(arr, low, pi - 1);
            sortByTitle(arr, pi + 1, high);
        }
    }

    private static int partition(Book[] arr, int low, int high) {
        Book pivot = arr[high];
        int i = (low - 1);

        for (int j = low; j <= high - 1; j++) {
            if (arr[j].getTitle().compareToIgnoreCase(pivot.getTitle()) <= 0) {
                i++;
                SortingAndSearching.swap(arr, i, j);
            }
        }
        SortingAndSearching.swap(arr, i + 1, high);
        return (i + 1);
    }
}