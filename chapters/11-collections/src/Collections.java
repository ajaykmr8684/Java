// =============================================================================
// Chapter 11 - Collections Framework
// =============================================================================
// Run: javac Collections.java && java Collections
// =============================================================================

import java.util.*;
import java.util.stream.*;

public class Collections {

    public static void main(String[] args) {
        System.out.println("=== Chapter 11: Collections Framework ===\n");

        demonstrateListOperations();
        demonstrateSetOperations();
        demonstrateMapOperations();
        demonstrateQueueDeque();
        demonstrateComparatorChaining();
        demonstrateIteratorSafety();
        runChallenges();
    }

    static void demonstrateListOperations() {
        System.out.println("--- List: ArrayList vs LinkedList ---");

        List<String> arrayList  = new ArrayList<>(Arrays.asList("b", "a", "d", "c"));
        List<String> linkedList = new LinkedList<>(arrayList);

        // ArrayList — random access O(1)
        System.out.println("ArrayList get(2): " + arrayList.get(2));
        java.util.Collections.sort(arrayList);
        System.out.println("ArrayList sorted: " + arrayList);

        // Remove safely while iterating
        Iterator<String> it = arrayList.iterator();
        while (it.hasNext()) {
            if (it.next().equals("b")) it.remove(); // safe removal
        }
        System.out.println("After removing 'b': " + arrayList + "\n");
    }

    static void demonstrateSetOperations() {
        System.out.println("--- Set: Hash / Linked / Tree ---");

        Set<Integer> hashSet    = new HashSet<>(Arrays.asList(5, 1, 3, 2, 4, 1, 3));
        Set<Integer> linkedSet  = new LinkedHashSet<>(Arrays.asList(5, 1, 3, 2, 4, 1, 3));
        Set<Integer> treeSet    = new TreeSet<>(Arrays.asList(5, 1, 3, 2, 4, 1, 3));

        System.out.println("HashSet    (no order):         " + hashSet);
        System.out.println("LinkedHashSet (insertion order): " + linkedSet);
        System.out.println("TreeSet    (sorted):           " + treeSet);

        // Set operations
        Set<Integer> a = new HashSet<>(Set.of(1, 2, 3, 4));
        Set<Integer> b = new HashSet<>(Set.of(3, 4, 5, 6));
        Set<Integer> union        = new HashSet<>(a); union.addAll(b);
        Set<Integer> intersection = new HashSet<>(a); intersection.retainAll(b);
        Set<Integer> difference   = new HashSet<>(a); difference.removeAll(b);
        System.out.println("Union:        " + new TreeSet<>(union));
        System.out.println("Intersection: " + new TreeSet<>(intersection));
        System.out.println("Difference:   " + new TreeSet<>(difference) + "\n");
    }

    static void demonstrateMapOperations() {
        System.out.println("--- Map: HashMap / LinkedHashMap / TreeMap ---");

        // Word counting
        String text = "the quick brown fox the lazy dog the fox";
        Map<String, Integer> freq = new HashMap<>();
        for (String word : text.split(" ")) {
            freq.merge(word, 1, Integer::sum); // merge is the cleanest way to count
        }
        System.out.println("Word frequency: " + new TreeMap<>(freq));

        // computeIfAbsent — build map of lists
        Map<Integer, List<String>> grouped = new HashMap<>();
        for (String word : text.split(" ")) {
            grouped.computeIfAbsent(word.length(), k -> new ArrayList<>()).add(word);
        }
        System.out.println("Grouped by length: " + grouped);

        // getOrDefault
        System.out.println("Count of 'cat': " + freq.getOrDefault("cat", 0));
        System.out.println("Count of 'the': " + freq.getOrDefault("the", 0) + "\n");
    }

    static void demonstrateQueueDeque() {
        System.out.println("--- Queue & Deque ---");

        // PriorityQueue — min-heap
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>(java.util.Collections.reverseOrder());

        int[] nums = {3, 1, 4, 1, 5, 9, 2, 6};
        for (int n : nums) { minHeap.offer(n); maxHeap.offer(n); }

        System.out.print("PriorityQueue (min order): ");
        while (!minHeap.isEmpty()) System.out.print(minHeap.poll() + " ");
        System.out.println();

        // Deque as Stack (prefer over java.util.Stack)
        Deque<String> stack = new ArrayDeque<>();
        stack.push("first"); stack.push("second"); stack.push("third");
        System.out.print("ArrayDeque as Stack (LIFO): ");
        while (!stack.isEmpty()) System.out.print(stack.pop() + " ");
        System.out.println("\n");
    }

    static void demonstrateComparatorChaining() {
        System.out.println("--- Comparator Chaining ---");
        List<Student> students = Arrays.asList(
            new Student("Alice", 3.9), new Student("Bob", 3.7),
            new Student("Carol", 3.9), new Student("Dave", 3.5)
        );

        // Sort by GPA desc, then name asc
        students.sort(Comparator.comparingDouble(Student::gpa).reversed()
                                .thenComparing(Student::name));
        students.forEach(System.out::println);
        System.out.println();
    }

    static void demonstrateIteratorSafety() {
        System.out.println("--- ConcurrentModificationException ---");
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));

        // WRONG — throws ConcurrentModificationException
        try {
            for (Integer n : list) {
                if (n % 2 == 0) list.remove(n); // modifying while iterating
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("Caught: ConcurrentModificationException (as expected)");
        }

        // RIGHT — use Iterator.remove() or removeIf (Java 8+)
        list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        list.removeIf(n -> n % 2 == 0); // removes evens safely
        System.out.println("After removeIf(even): " + list + "\n");
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        // Challenge #1: Word frequency
        System.out.println("Challenge #1: Word frequency");
        String sentence = "to be or not to be that is the question";
        Map<String, Long> wordFreq = wordFrequency(sentence);
        System.out.println("  " + wordFreq);

        // Challenge #2: First non-repeating char
        System.out.println("\nChallenge #2: First non-repeating char");
        String[] inputs = {"aabbcde", "aabb", "abcabc"};
        for (String s : inputs) {
            Character c = firstNonRepeating(s);
            System.out.printf("  %-10s → '%s'%n", s, c == null ? "none" : c);
        }

        // Challenge #3: Group anagrams
        System.out.println("\nChallenge #3: Group anagrams");
        List<String> words = Arrays.asList("eat","tea","tan","ate","nat","bat");
        System.out.println("  Input: " + words);
        System.out.println("  Grouped: " + groupAnagrams(words));

        // Challenge #4: LRU Cache
        System.out.println("\nChallenge #4: LRU Cache (capacity=3)");
        LRUCache<Integer, String> lru = new LRUCache<>(3);
        lru.put(1, "one"); lru.put(2, "two"); lru.put(3, "three");
        System.out.println("  get(1)=" + lru.get(1)     + " → accesses 1");
        lru.put(4, "four"); // evicts LRU (key 2 since key 1 was recently accessed)
        System.out.println("  get(2)=" + lru.get(2)     + " (evicted)");
        System.out.println("  get(3)=" + lru.get(3));
        System.out.println("  get(4)=" + lru.get(4));

        // Challenge #5: Top K frequent elements
        System.out.println("\nChallenge #5: Top 2 frequent elements");
        int[] nums = {1,1,1,2,2,3,4,4,4,4};
        System.out.println("  Array: " + Arrays.toString(nums));
        System.out.println("  Top 2: " + topKFrequent(nums, 2));
    }

    // Challenge #1
    static Map<String, Long> wordFrequency(String text) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (String w : text.split("\\s+")) map.merge(w, 1L, Long::sum);
        // Sort by frequency descending
        return map.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                (a, b) -> a, LinkedHashMap::new));
    }

    // Challenge #2
    static Character firstNonRepeating(String s) {
        Map<Character, Integer> count = new LinkedHashMap<>(); // preserves insertion order
        for (char c : s.toCharArray()) count.merge(c, 1, Integer::sum);
        for (Map.Entry<Character, Integer> e : count.entrySet())
            if (e.getValue() == 1) return e.getKey();
        return null;
    }

    // Challenge #3
    static Map<String, List<String>> groupAnagrams(List<String> words) {
        Map<String, List<String>> map = new HashMap<>();
        for (String word : words) {
            char[] sorted = word.toCharArray();
            Arrays.sort(sorted);
            String key = new String(sorted);
            map.computeIfAbsent(key, k -> new ArrayList<>()).add(word);
        }
        return map;
    }

    // Challenge #4: LRU Cache using LinkedHashMap's access-order mode
    static class LRUCache<K, V> {
        private final int capacity;
        private final LinkedHashMap<K, V> cache;

        LRUCache(int capacity) {
            this.capacity = capacity;
            // accessOrder=true: get() moves entry to end (most recently used = last)
            this.cache = new LinkedHashMap<>(capacity, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                    return size() > capacity; // evict when over capacity
                }
            };
        }

        public V get(K key) { return cache.getOrDefault(key, null); }
        public void put(K key, V value) { cache.put(key, value); }
    }

    // Challenge #5: Top K frequent using min-heap
    static List<Integer> topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int n : nums) freq.merge(n, 1, Integer::sum);

        // Min-heap: keep only k elements, smallest at top
        PriorityQueue<Integer> heap = new PriorityQueue<>(Comparator.comparingInt(freq::get));
        for (int key : freq.keySet()) {
            heap.offer(key);
            if (heap.size() > k) heap.poll(); // remove least frequent
        }

        List<Integer> result = new ArrayList<>(heap);
        result.sort(Comparator.comparingInt(freq::get).reversed());
        return result;
    }

    record Student(String name, double gpa) {}
}
