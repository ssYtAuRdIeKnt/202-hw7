import java.util.Arrays;
import java.util.Random;

public class QuickSortHomework {
    static class Counter {
        long comparisons;
    }

    static class Result {
        long timeNs;
        long comparisons;

        Result(long timeNs, long comparisons) {
            this.timeNs = timeNs;
            this.comparisons = comparisons;
        }
    }

    public static void main(String[] args) {
        int[] sizes = {1000, 5000, 10000, 20000, 50000, 100000};

        for (int size : sizes) {
            int[] base = randomArray(size, 42L + size);
            warmUp(base);

            Result merge = measureMergeSort(base, 5);
            Result quick = measureQuickSort(base, 5);
            Result heap = measureHeapSort(base, 5);

            System.out.println(size + "," + merge.timeNs + "," + merge.comparisons + "," + quick.timeNs + "," + quick.comparisons + "," + heap.timeNs + "," + heap.comparisons);
        }
    }

    static void warmUp(int[] base) {
        for (int i = 0; i < 2; i++) {
            mergeSort(Arrays.copyOf(base, base.length), new Counter());
            quickSort(Arrays.copyOf(base, base.length), new Counter());
            heapSort(Arrays.copyOf(base, base.length), new Counter());
        }
    }

    static int[] randomArray(int size, long seed) {
        Random random = new Random(seed);
        int[] array = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(1_000_000);
        }
        return array;
    }

    static Result measureMergeSort(int[] base, int repeats) {
        long[] times = new long[repeats];
        long comparisons = 0;
        for (int i = 0; i < repeats; i++) {
            int[] copy = Arrays.copyOf(base, base.length);
            Counter counter = new Counter();
            long start = System.nanoTime();
            mergeSort(copy, counter);
            long end = System.nanoTime();
            times[i] = end - start;
            comparisons = counter.comparisons;
        }
        Arrays.sort(times);
        return new Result(times[repeats / 2], comparisons);
    }

    static Result measureQuickSort(int[] base, int repeats) {
        long[] times = new long[repeats];
        long comparisons = 0;
        for (int i = 0; i < repeats; i++) {
            int[] copy = Arrays.copyOf(base, base.length);
            Counter counter = new Counter();
            long start = System.nanoTime();
            quickSort(copy, counter);
            long end = System.nanoTime();
            times[i] = end - start;
            comparisons = counter.comparisons;
        }
        Arrays.sort(times);
        return new Result(times[repeats / 2], comparisons);
    }

    static Result measureHeapSort(int[] base, int repeats) {
        long[] times = new long[repeats];
        long comparisons = 0;
        for (int i = 0; i < repeats; i++) {
            int[] copy = Arrays.copyOf(base, base.length);
            Counter counter = new Counter();
            long start = System.nanoTime();
            heapSort(copy, counter);
            long end = System.nanoTime();
            times[i] = end - start;
            comparisons = counter.comparisons;
        }
        Arrays.sort(times);
        return new Result(times[repeats / 2], comparisons);
    }

    static void mergeSort(int[] a, Counter counter) {
        int[] temp = new int[a.length];
        mergeSort(a, temp, 0, a.length - 1, counter);
    }

    static void mergeSort(int[] a, int[] temp, int left, int right, Counter counter) {
        if (left >= right) {
            return;
        }

        int mid = (left + right) / 2;
        mergeSort(a, temp, left, mid, counter);
        mergeSort(a, temp, mid + 1, right, counter);
        merge(a, temp, left, mid, right, counter);
    }

    static void merge(int[] a, int[] temp, int left, int mid, int right, Counter counter) {
        for (int i = left; i <= right; i++) {
            temp[i] = a[i];
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            counter.comparisons++;
            if (temp[i] <= temp[j]) {
                a[k++] = temp[i++];
            } else {
                a[k++] = temp[j++];
            }
        }

        while (i <= mid) {
            a[k++] = temp[i++];
        }

        while (j <= right) {
            a[k++] = temp[j++];
        }
    }

    static void quickSort(int[] a, Counter counter) {
        quickSort(a, 0, a.length - 1, counter);
    }

    static void quickSort(int[] a, int left, int right, Counter counter) {
        if (left >= right) {
            return;
        }

        int pivotIndex = partition(a, left, right, counter);
        quickSort(a, left, pivotIndex - 1, counter);
        quickSort(a, pivotIndex + 1, right, counter);
    }

    static int partition(int[] a, int left, int right, Counter counter) {
        int pivot = a[right];
        int i = left - 1;

        for (int j = left; j < right; j++) {
            counter.comparisons++;
            if (a[j] <= pivot) {
                i++;
                swap(a, i, j);
            }
        }

        swap(a, i + 1, right);
        return i + 1;
    }

    static void heapSort(int[] a, Counter counter) {
        int n = a.length;

        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(a, n, i, counter);
        }

        for (int i = n - 1; i > 0; i--) {
            swap(a, 0, i);
            heapify(a, i, 0, counter);
        }
    }

    static void heapify(int[] a, int n, int i, Counter counter) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;

        if (left < n) {
            counter.comparisons++;
            if (a[left] > a[largest]) {
                largest = left;
            }
        }

        if (right < n) {
            counter.comparisons++;
            if (a[right] > a[largest]) {
                largest = right;
            }
        }

        if (largest != i) {
            swap(a, i, largest);
            heapify(a, n, largest, counter);
        }
    }

    static void swap(int[] a, int i, int j) {
        int temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }
}
