// =============================================================================
// Chapter 09 - Strings & StringBuilder
// =============================================================================
// Run: javac Strings.java && java Strings
// =============================================================================

import java.util.*;

public class Strings {

    public static void main(String[] args) {
        System.out.println("=== Chapter 09: Strings & StringBuilder ===\n");

        demonstrateStringPool();
        demonstrateStringMethods();
        demonstrateStringBuilderPerformance();
        runChallenges();
    }

    static void demonstrateStringPool() {
        System.out.println("--- String Pool & Immutability ---");
        String s1 = "hello";
        String s2 = "hello";
        String s3 = new String("hello");
        String s4 = s3.intern();

        System.out.println("s1 == s2 (both literals):    " + (s1 == s2));  // true
        System.out.println("s1 == s3 (new String):       " + (s1 == s3));  // false
        System.out.println("s1 == s4 (s3.intern()):      " + (s1 == s4));  // true
        System.out.println("s1.equals(s3):               " + s1.equals(s3)); // true

        // Immutability
        String original = "hello";
        original.toUpperCase();  // creates new string, ignores it
        System.out.println("After .toUpperCase() (ignored): " + original); // still "hello"
        String upper = original.toUpperCase();
        System.out.println("After reassignment:              " + upper + "\n");
    }

    static void demonstrateStringMethods() {
        System.out.println("--- Common String Methods ---");
        String s = "  Hello, World!  ";
        System.out.println("Original:      '" + s + "'");
        System.out.println("trim():        '" + s.trim() + "'");
        System.out.println("length():       " + s.length());
        System.out.println("toLowerCase():  " + s.trim().toLowerCase());
        System.out.println("contains():     " + s.contains("World"));
        System.out.println("replace():     '" + s.trim().replace("World", "Java") + "'");
        System.out.println("substring(2,7): " + s.trim().substring(0, 5));
        System.out.println("indexOf('o'):   " + s.indexOf('o'));
        System.out.println("split(', '):   " + Arrays.toString(s.trim().split(", ")));
        System.out.println("isBlank():      " + "   ".isBlank()); // Java 11+
        System.out.println("repeat(3):     '" + "ab".repeat(3) + "'\n"); // Java 11+
    }

    // -------------------------------------------------------------------------
    // Challenge #6: StringBuilder vs String concat performance
    // -------------------------------------------------------------------------
    static void demonstrateStringBuilderPerformance() {
        System.out.println("--- StringBuilder vs String concat performance (Challenge #6) ---");
        int n = 10_000;

        long start = System.currentTimeMillis();
        String byConcat = "";
        for (int i = 0; i < n; i++) byConcat += i;
        long concatTime = System.currentTimeMillis() - start;

        start = System.currentTimeMillis();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(i);
        String byBuilder = sb.toString();
        long builderTime = System.currentTimeMillis() - start;

        System.out.printf("String concat (%d iters):      %d ms%n", n, concatTime);
        System.out.printf("StringBuilder (%d iters):      %d ms%n", n, builderTime);
        System.out.printf("Speedup: ~%.0fx%n%n", Math.max(1.0, (double)concatTime / Math.max(1, builderTime)));
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        // Challenge #1: Palindrome
        System.out.println("Challenge #1: Palindrome check");
        String[] words = {"racecar", "hello", "level", "noon", "world"};
        for (String w : words)
            System.out.printf("  %-8s → %b%n", w, isPalindrome(w));

        // Challenge #2: Character frequency
        System.out.println("\nChallenge #2: Character frequency in 'programming'");
        Map<Character, Integer> freq = charFrequency("programming");
        System.out.println("  " + freq);

        // Challenge #3: Reverse words
        System.out.println("\nChallenge #3: Reverse words");
        String sentence = "Hello World Java Interview";
        System.out.println("  Original:  " + sentence);
        System.out.println("  Reversed:  " + reverseWords(sentence));

        // Challenge #4: Anagram check
        System.out.println("\nChallenge #4: Anagram check");
        System.out.println("  listen / silent: " + isAnagram("listen", "silent"));
        System.out.println("  hello / world:   " + isAnagram("hello", "world"));

        // Challenge #5: Longest substring without repeating chars
        System.out.println("\nChallenge #5: Longest substring without repeating chars");
        String[] inputs = {"abcabcbb", "bbbbb", "pwwkew", "abcdef"};
        for (String inp : inputs)
            System.out.printf("  %-10s → length=%d, substr='%s'%n",
                inp, longestUniqueSubstring(inp), longestUniqueSubstringStr(inp));

        // Challenge #7: String compression
        System.out.println("\nChallenge #7: String compression");
        String[] toCompress = {"aabccc", "aaaa", "abcd", "aabbcc"};
        for (String inp : toCompress)
            System.out.printf("  %-10s → %s%n", inp, compress(inp));
    }

    // Challenge #1: Palindrome (two-pointer approach)
    static boolean isPalindrome(String s) {
        s = s.toLowerCase().replaceAll("[^a-z0-9]", ""); // normalize
        int left = 0, right = s.length() - 1;
        while (left < right) {
            if (s.charAt(left) != s.charAt(right)) return false;
            left++;
            right--;
        }
        return true;
    }

    // Challenge #2: Character frequency
    static Map<Character, Integer> charFrequency(String s) {
        Map<Character, Integer> map = new LinkedHashMap<>();
        for (char c : s.toCharArray()) {
            map.merge(c, 1, Integer::sum);
        }
        return map;
    }

    // Challenge #3: Reverse words
    static String reverseWords(String s) {
        String[] words = s.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = words.length - 1; i >= 0; i--) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(words[i]);
        }
        return sb.toString();
    }

    // Challenge #4: Anagram — sort and compare
    static boolean isAnagram(String a, String b) {
        if (a.length() != b.length()) return false;
        char[] ca = a.toLowerCase().toCharArray();
        char[] cb = b.toLowerCase().toCharArray();
        Arrays.sort(ca);
        Arrays.sort(cb);
        return Arrays.equals(ca, cb);
    }

    // Challenge #5: Longest substring without repeating characters — sliding window O(n)
    static int longestUniqueSubstring(String s) {
        int max = 0, left = 0;
        Map<Character, Integer> lastSeen = new HashMap<>();
        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            if (lastSeen.containsKey(c) && lastSeen.get(c) >= left) {
                left = lastSeen.get(c) + 1; // shrink window
            }
            lastSeen.put(c, right);
            max = Math.max(max, right - left + 1);
        }
        return max;
    }

    static String longestUniqueSubstringStr(String s) {
        int maxLen = 0, maxStart = 0, left = 0;
        Map<Character, Integer> lastSeen = new HashMap<>();
        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            if (lastSeen.containsKey(c) && lastSeen.get(c) >= left)
                left = lastSeen.get(c) + 1;
            lastSeen.put(c, right);
            if (right - left + 1 > maxLen) {
                maxLen  = right - left + 1;
                maxStart = left;
            }
        }
        return s.substring(maxStart, maxStart + maxLen);
    }

    // Challenge #7: String compression "aabccc" → "a2b1c3"
    static String compress(String s) {
        if (s == null || s.isEmpty()) return s;
        StringBuilder sb = new StringBuilder();
        int count = 1;
        for (int i = 1; i <= s.length(); i++) {
            if (i < s.length() && s.charAt(i) == s.charAt(i - 1)) {
                count++;
            } else {
                sb.append(s.charAt(i - 1)).append(count);
                count = 1;
            }
        }
        String compressed = sb.toString();
        return compressed.length() < s.length() ? compressed : s;
    }
}
