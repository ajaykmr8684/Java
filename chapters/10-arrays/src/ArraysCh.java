// =============================================================================
// Chapter 10 - Arrays
// =============================================================================
// Run: javac ArraysCh.java && java ArraysCh
// =============================================================================

import java.util.*;

public class ArraysCh {

    public static void main(String[] args) {
        System.out.println("=== Chapter 10: Arrays ===\n");

        demonstrateArrayBasics();
        demonstrate2DArrays();
        demonstrateArraysUtility();
        runChallenges();
    }

    static void demonstrateArrayBasics() {
        System.out.println("--- Array Basics ---");
        int[] arr = {5, 3, 8, 1, 9, 2, 7, 4, 6};
        System.out.println("Array: " + Arrays.toString(arr));
        System.out.println("Length: " + arr.length);
        System.out.println("First: " + arr[0] + ", Last: " + arr[arr.length - 1]);

        // == vs Arrays.equals
        int[] a = {1, 2, 3};
        int[] b = {1, 2, 3};
        System.out.println("\na == b:             " + (a == b));          // false
        System.out.println("Arrays.equals(a,b): " + Arrays.equals(a, b)); // true

        // Default values
        int[]    ints  = new int[3];
        String[] strs  = new String[3];
        System.out.println("\nDefault int[]:    " + Arrays.toString(ints));
        System.out.println("Default String[]: " + Arrays.toString(strs) + "\n");
    }

    static void demonstrate2DArrays() {
        System.out.println("--- 2D Arrays ---");
        int[][] matrix = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
        };
        System.out.println("Matrix:");
        for (int[] row : matrix) {
            System.out.println("  " + Arrays.toString(row));
        }
        System.out.println("deepToString: " + Arrays.deepToString(matrix) + "\n");
    }

    static void demonstrateArraysUtility() {
        System.out.println("--- java.util.Arrays Utility ---");
        int[] arr = {5, 3, 8, 1, 9, 2};
        System.out.println("Before sort: " + Arrays.toString(arr));
        Arrays.sort(arr);
        System.out.println("After sort:  " + Arrays.toString(arr));

        int idx = Arrays.binarySearch(arr, 8);
        System.out.println("binarySearch(8): index " + idx);

        int[] copy = Arrays.copyOf(arr, 10); // extend with zeros
        System.out.println("copyOf (extended): " + Arrays.toString(copy));

        int[] filled = new int[5];
        Arrays.fill(filled, -1);
        System.out.println("fill(-1): " + Arrays.toString(filled) + "\n");
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        int[] arr = {3, 1, 4, 1, 5, 9, 2, 6, 5, 3};

        // Challenge #1: Min and Max in one pass
        System.out.println("Challenge #1: Min and Max");
        int[] minMax = findMinMax(arr);
        System.out.printf("  Array: %s%n  Min=%d, Max=%d%n%n", Arrays.toString(arr), minMax[0], minMax[1]);

        // Challenge #2: Rotate right by k
        System.out.println("Challenge #2: Rotate right by 3");
        int[] toRotate = {1, 2, 3, 4, 5, 6, 7};
        System.out.println("  Before: " + Arrays.toString(toRotate));
        rotateRight(toRotate, 3);
        System.out.println("  After:  " + Arrays.toString(toRotate) + "\n");

        // Challenge #3: Pairs summing to target
        System.out.println("Challenge #3: Pairs summing to 10");
        int[] pairs = {1, 9, 3, 7, 4, 6, 5, 5, 2, 8};
        findPairsWithSum(pairs, 10);

        // Challenge #4: Merge sorted arrays
        System.out.println("\nChallenge #4: Merge sorted arrays");
        int[] a = {1, 3, 5, 7};
        int[] b = {2, 4, 6, 8, 10};
        System.out.println("  " + Arrays.toString(a) + " + " + Arrays.toString(b));
        System.out.println("  Merged: " + Arrays.toString(mergeSorted(a, b)));

        // Challenge #5: Missing number
        System.out.println("\nChallenge #5: Missing number in [1..N]");
        int[] arr5 = {1, 2, 4, 5, 6};  // 3 is missing, N=6
        System.out.println("  Array: " + Arrays.toString(arr5));
        System.out.println("  Missing: " + findMissing(arr5, 6));

        // Challenge #6: Spiral traversal
        System.out.println("\nChallenge #6: Spiral traversal");
        int[][] spiral = {
            { 1,  2,  3,  4},
            { 5,  6,  7,  8},
            { 9, 10, 11, 12},
            {13, 14, 15, 16}
        };
        System.out.println("  Matrix: ");
        for (int[] row : spiral) System.out.println("    " + Arrays.toString(row));
        System.out.println("  Spiral: " + Arrays.toString(spiralOrder(spiral)));

        // Challenge #7: Kadane's algorithm
        System.out.println("\nChallenge #7: Maximum subarray sum (Kadane's)");
        int[] kadane = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        int[] result = maxSubarray(kadane);
        System.out.printf("  Array: %s%n  Max sum=%d, from index %d to %d%n",
            Arrays.toString(kadane), result[0], result[1], result[2]);
    }

    // Challenge #1: O(n) single pass
    static int[] findMinMax(int[] arr) {
        int min = arr[0], max = arr[0];
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < min) min = arr[i];
            if (arr[i] > max) max = arr[i];
        }
        return new int[]{min, max};
    }

    // Challenge #2: In-place rotation using reverse trick — O(n) time, O(1) space
    static void rotateRight(int[] arr, int k) {
        int n = arr.length;
        k = k % n; // handle k > n
        reverse(arr, 0, n - 1);     // reverse all
        reverse(arr, 0, k - 1);     // reverse first k
        reverse(arr, k, n - 1);     // reverse rest
    }

    static void reverse(int[] arr, int left, int right) {
        while (left < right) {
            int tmp = arr[left]; arr[left] = arr[right]; arr[right] = tmp;
            left++; right--;
        }
    }

    // Challenge #3: Using a HashSet — O(n)
    static void findPairsWithSum(int[] arr, int target) {
        Set<Integer> seen = new HashSet<>();
        Set<String> reported = new HashSet<>();
        for (int x : arr) {
            int complement = target - x;
            if (seen.contains(complement)) {
                int lo = Math.min(x, complement), hi = Math.max(x, complement);
                String pair = lo + "+" + hi;
                if (reported.add(pair))
                    System.out.println("  Pair: " + lo + " + " + hi + " = " + target);
            }
            seen.add(x);
        }
    }

    // Challenge #4: Merge two sorted arrays — O(n+m)
    static int[] mergeSorted(int[] a, int[] b) {
        int[] result = new int[a.length + b.length];
        int i = 0, j = 0, k = 0;
        while (i < a.length && j < b.length)
            result[k++] = a[i] <= b[j] ? a[i++] : b[j++];
        while (i < a.length) result[k++] = a[i++];
        while (j < b.length) result[k++] = b[j++];
        return result;
    }

    // Challenge #5: Missing number using sum formula — O(n), O(1)
    static int findMissing(int[] arr, int n) {
        long expected = (long) n * (n + 1) / 2; // sum of 1..N
        long actual = 0;
        for (int x : arr) actual += x;
        return (int)(expected - actual);
    }

    // Challenge #6: Spiral order — O(n*m)
    static int[] spiralOrder(int[][] matrix) {
        int top = 0, bottom = matrix.length - 1;
        int left = 0, right = matrix[0].length - 1;
        int[] result = new int[matrix.length * matrix[0].length];
        int idx = 0;

        while (top <= bottom && left <= right) {
            for (int c = left;  c <= right;  c++) result[idx++] = matrix[top][c];
            top++;
            for (int r = top;   r <= bottom; r++) result[idx++] = matrix[r][right];
            right--;
            if (top <= bottom) {
                for (int c = right; c >= left;  c--) result[idx++] = matrix[bottom][c];
                bottom--;
            }
            if (left <= right) {
                for (int r = bottom; r >= top; r--) result[idx++] = matrix[r][left];
                left++;
            }
        }
        return result;
    }

    // Challenge #7: Kadane's algorithm — O(n), returns [maxSum, startIdx, endIdx]
    static int[] maxSubarray(int[] arr) {
        int maxSum = arr[0], currentSum = arr[0];
        int start = 0, end = 0, tempStart = 0;

        for (int i = 1; i < arr.length; i++) {
            if (currentSum + arr[i] < arr[i]) {
                currentSum = arr[i];
                tempStart  = i;
            } else {
                currentSum += arr[i];
            }
            if (currentSum > maxSum) {
                maxSum = currentSum;
                start  = tempStart;
                end    = i;
            }
        }
        return new int[]{maxSum, start, end};
    }
}
