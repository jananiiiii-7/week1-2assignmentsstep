import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class RealTimeAnalyticsDashboard {

    // pageUrl -> total visits
    private ConcurrentHashMap<String, AtomicInteger> pageViews;

    // pageUrl -> unique users
    private ConcurrentHashMap<String, Set<String>> uniqueVisitors;

    // traffic source -> count
    private ConcurrentHashMap<String, AtomicInteger> trafficSourceCount;

    public RealTimeAnalyticsDashboard() {
        pageViews = new ConcurrentHashMap<>();
        uniqueVisitors = new ConcurrentHashMap<>();
        trafficSourceCount = new ConcurrentHashMap<>();
        startDashboardUpdater();
    }

    // Process incoming event
    public void processEvent(String url, String userId, String source) {

        // Update page views
        pageViews
                .computeIfAbsent(url, k -> new AtomicInteger(0))
                .incrementAndGet();

        // Update unique visitors
        uniqueVisitors
                .computeIfAbsent(url, k -> ConcurrentHashMap.newKeySet())
                .add(userId);

        // Update traffic source
        trafficSourceCount
                .computeIfAbsent(source, k -> new AtomicInteger(0))
                .incrementAndGet();
    }

    // Get Top 10 pages
    private List<Map.Entry<String, AtomicInteger>> getTopPages() {

        PriorityQueue<Map.Entry<String, AtomicInteger>> minHeap =
                new PriorityQueue<>(Comparator.comparingInt(e -> e.getValue().get()));

        for (Map.Entry<String, AtomicInteger> entry : pageViews.entrySet()) {
            minHeap.offer(entry);
            if (minHeap.size() > 10) {
                minHeap.poll();
            }
        }

        List<Map.Entry<String, AtomicInteger>> result =
                new ArrayList<>(minHeap);

        result.sort((a, b) ->
                b.getValue().get() - a.getValue().get());

        return result;
    }

    // Display dashboard
    public void displayDashboard() {

        System.out.println("\n===== REAL-TIME DASHBOARD =====");

        System.out.println("Top Pages:");

        int rank = 1;
        for (Map.Entry<String, AtomicInteger> entry : getTopPages()) {
            String url = entry.getKey();
            int totalViews = entry.getValue().get();
            int uniqueCount = uniqueVisitors.get(url).size();

            System.out.println(rank++ + ". " + url +
                    " - " + totalViews + " views (" +
                    uniqueCount + " unique)");
        }

        System.out.println("\nTraffic Sources:");
        for (Map.Entry<String, AtomicInteger> entry :
                trafficSourceCount.entrySet()) {
            System.out.println(entry.getKey() + " - "
                    + entry.getValue().get());
        }

        System.out.println("================================");
    }

    // Update dashboard every 5 seconds
    private void startDashboardUpdater() {

        ScheduledExecutorService scheduler =
                Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(() -> {
            displayDashboard();
        }, 5, 5, TimeUnit.SECONDS);
    }

    // Test
    public static void main(String[] args) throws InterruptedException {

        RealTimeAnalyticsDashboard dashboard =
                new RealTimeAnalyticsDashboard();

        // Simulate incoming traffic
        for (int i = 0; i < 1000; i++) {
            dashboard.processEvent(
                    "/article/breaking-news",
                    "user_" + i,
                    "google"
            );

            dashboard.processEvent(
                    "/sports/championship",
                    "user_" + (i + 1000),
                    "facebook"
            );
        }

        // Keep program running
        Thread.sleep(20000);
    }
}