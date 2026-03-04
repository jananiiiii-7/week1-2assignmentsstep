import java.util.*;

public class MultiLevelCacheSystem {

    // ---------- Video Model ----------
    static class Video {
        String videoId;
        String data;

        public Video(String videoId, String data) {
            this.videoId = videoId;
            this.data = data;
        }
    }

    // ---------- LRU Cache using LinkedHashMap ----------
    static class LRUCache<K, V> extends LinkedHashMap<K, V> {
        private final int capacity;

        public LRUCache(int capacity) {
            super(capacity, 0.75f, true); // access-order
            this.capacity = capacity;
        }

        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > capacity;
        }
    }

    // ---------- Cache Levels ----------
    private final LRUCache<String, Video> L1;
    private final LRUCache<String, Video> L2;
    private final Map<String, Video> L3Database;

    // Stats
    private int l1Hits = 0, l2Hits = 0, l3Hits = 0;
    private int totalRequests = 0;

    public MultiLevelCacheSystem() {
        L1 = new LRUCache<>(10000);     // L1: Memory
        L2 = new LRUCache<>(100000);    // L2: SSD
        L3Database = new HashMap<>();   // L3: DB
    }

    // Add video to DB
    public void addVideoToDatabase(String id, String content) {
        L3Database.put(id, new Video(id, content));
    }

    // Main Access Method
    public Video getVideo(String videoId) {

        totalRequests++;

        // ----- L1 -----
        if (L1.containsKey(videoId)) {
            l1Hits++;
            System.out.println("L1 HIT (0.5ms)");
            return L1.get(videoId);
        }

        System.out.println("L1 MISS (0.5ms)");

        // ----- L2 -----
        if (L2.containsKey(videoId)) {
            l2Hits++;
            System.out.println("L2 HIT (5ms)");
            Video v = L2.get(videoId);

            // Promote to L1
            L1.put(videoId, v);
            System.out.println("Promoted to L1");

            return v;
        }

        System.out.println("L2 MISS (5ms)");

        // ----- L3 -----
        if (L3Database.containsKey(videoId)) {
            l3Hits++;
            System.out.println("L3 DATABASE HIT (150ms)");

            Video v = L3Database.get(videoId);

            // Add to L2 first
            L2.put(videoId, v);

            return v;
        }

        System.out.println("Video not found.");
        return null;
    }

    // Invalidate content
    public void invalidate(String videoId) {
        L1.remove(videoId);
        L2.remove(videoId);
        L3Database.remove(videoId);
        System.out.println("Invalidated: " + videoId);
    }

    // Statistics
    public void getStatistics() {

        double l1Rate = (l1Hits * 100.0) / totalRequests;
        double l2Rate = (l2Hits * 100.0) / totalRequests;
        double l3Rate = (l3Hits * 100.0) / totalRequests;

        System.out.println("\nCache Statistics:");
        System.out.printf("L1 Hit Rate: %.2f%%\n", l1Rate);
        System.out.printf("L2 Hit Rate: %.2f%%\n", l2Rate);
        System.out.printf("L3 Hit Rate: %.2f%%\n", l3Rate);

        double overallHitRate =
                ((l1Hits + l2Hits) * 100.0) / totalRequests;

        System.out.printf("Overall Cache Hit Rate: %.2f%%\n", overallHitRate);
    }

    // Demo
    public static void main(String[] args) {

        MultiLevelCacheSystem cache =
                new MultiLevelCacheSystem();

        // Simulate database
        cache.addVideoToDatabase("video_123", "Movie Data A");
        cache.addVideoToDatabase("video_999", "Movie Data B");

        System.out.println("\nFirst Request:");
        cache.getVideo("video_123");

        System.out.println("\nSecond Request:");
        cache.getVideo("video_123");

        System.out.println("\nAnother Video:");
        cache.getVideo("video_999");

        cache.getStatistics();
    }
}