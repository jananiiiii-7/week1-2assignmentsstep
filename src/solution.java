import java.util.*;

public class AutocompleteSystem {

    // Global frequency store
    private final Map<String, Integer> queryFrequency;

    // Trie root
    private final TrieNode root;

    // Top K suggestions
    private static final int TOP_K = 10;

    public AutocompleteSystem() {
        queryFrequency = new HashMap<>();
        root = new TrieNode();
    }

    // Trie Node
    static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        boolean isEnd;
        // Store top queries for this prefix
        PriorityQueue<String> topQueries =
                new PriorityQueue<>(
                        (a, b) -> 0 // placeholder comparator
                );
    }

    // Insert query into system
    public void insert(String query, int frequency) {

        queryFrequency.put(query,
                queryFrequency.getOrDefault(query, 0) + frequency);

        TrieNode node = root;

        for (char c : query.toCharArray()) {

            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);

            updateTopQueries(node, query);
        }

        node.isEnd = true;
    }

    private void updateTopQueries(TrieNode node, String query) {

        PriorityQueue<String> heap =
                new PriorityQueue<>(
                        (a, b) ->
                                queryFrequency.get(a)
                                        - queryFrequency.get(b)
                );

        heap.addAll(node.topQueries);
        heap.add(query);

        if (heap.size() > TOP_K) {
            heap.poll(); // remove lowest frequency
        }

        node.topQueries = heap;
    }

    // Search suggestions by prefix
    public List<String> search(String prefix) {

        TrieNode node = root;

        for (char c : prefix.toCharArray()) {

            if (!node.children.containsKey(c)) {
                return Collections.emptyList();
            }

            node = node.children.get(c);
        }

        List<String> result =
                new ArrayList<>(node.topQueries);

        result.sort((a, b) ->
                queryFrequency.get(b)
                        - queryFrequency.get(a));

        return result;
    }

    // Update frequency dynamically
    public void updateFrequency(String query) {
        insert(query, 1);
    }

    // Demo
    public static void main(String[] args) {

        AutocompleteSystem system =
                new AutocompleteSystem();

        system.insert("java tutorial", 1234567);
        system.insert("javascript", 987654);
        system.insert("java download", 456789);

        System.out.println(
                system.search("jav")
        );

        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");

        System.out.println(
                system.search("java 21")
        );
    }
}