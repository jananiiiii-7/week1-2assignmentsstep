import java.util.*;

public class PlagiarismDetector {

    private static final int N = 5; // 5-gram

    // ngram -> documents containing it
    private Map<String, Set<String>> ngramIndex;

    // document -> total ngram count
    private Map<String, Integer> documentNgramCount;

    public PlagiarismDetector() {
        ngramIndex = new HashMap<>();
        documentNgramCount = new HashMap<>();
    }

    // Add document to database
    public void addDocument(String documentId, String content) {
        List<String> ngrams = generateNgrams(content);

        documentNgramCount.put(documentId, ngrams.size());

        for (String ngram : ngrams) {
            ngramIndex
                    .computeIfAbsent(ngram, k -> new HashSet<>())
                    .add(documentId);
        }

        System.out.println("Document " + documentId +
                " indexed with " + ngrams.size() + " n-grams.");
    }

    // Analyze new document
    public void analyzeDocument(String documentId, String content) {

        List<String> ngrams = generateNgrams(content);
        Map<String, Integer> matchCounts = new HashMap<>();

        for (String ngram : ngrams) {
            Set<String> docs = ngramIndex.get(ngram);

            if (docs != null) {
                for (String doc : docs) {
                    matchCounts.put(doc,
                            matchCounts.getOrDefault(doc, 0) + 1);
                }
            }
        }

        System.out.println("Extracted " + ngrams.size() + " n-grams");

        String mostSimilarDoc = null;
        double highestSimilarity = 0;

        for (Map.Entry<String, Integer> entry : matchCounts.entrySet()) {

            String doc = entry.getKey();
            int matches = entry.getValue();
            int totalNgrams = documentNgramCount.get(doc);

            double similarity =
                    (matches * 100.0) / ngrams.size();

            System.out.println("Found " + matches +
                    " matching n-grams with \"" + doc + "\"");
            System.out.printf("Similarity: %.2f%%\n", similarity);

            if (similarity > highestSimilarity) {
                highestSimilarity = similarity;
                mostSimilarDoc = doc;
            }
        }

        if (highestSimilarity > 60) {
            System.out.println("PLAGIARISM DETECTED with \"" +
                    mostSimilarDoc + "\"");
        } else {
            System.out.println("No major plagiarism detected.");
        }
    }

    // Generate n-grams
    private List<String> generateNgrams(String text) {

        String[] words = text.toLowerCase()
                .replaceAll("[^a-zA-Z0-9 ]", "")
                .split("\\s+");

        List<String> ngrams = new ArrayList<>();

        for (int i = 0; i <= words.length - N; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < N; j++) {
                sb.append(words[i + j]).append(" ");
            }
            ngrams.add(sb.toString().trim());
        }

        return ngrams;
    }

    // Main method for testing
    public static void main(String[] args) {

        PlagiarismDetector detector = new PlagiarismDetector();

        String essay1 = "Data structures and algorithms are important in computer science. "
                + "They help in solving complex problems efficiently.";

        String essay2 = "Data structures and algorithms are important in computer science. "
                + "They help solve complex problems efficiently.";

        String essay3 = "Machine learning and artificial intelligence are modern technologies.";

        detector.addDocument("essay_089.txt", essay1);
        detector.addDocument("essay_092.txt", essay2);

        System.out.println("\nAnalyzing new document:\n");

        detector.analyzeDocument("essay_123.txt", essay2);
    }
}