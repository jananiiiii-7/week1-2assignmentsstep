import java.util.*;
import java.util.concurrent.*;

public class DNSCacheSystem {

    // DNS Entry
    static class DNSEntry {
        String domain;
        String ipAddress;
        long expiryTime;

        DNSEntry(String domain, String ipAddress, long ttlSeconds) {
            this.domain = domain;
            this.ipAddress = ipAddress;
            this.expiryTime = System.currentTimeMillis() + (ttlSeconds * 1000);
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    // LRU Cache
    private final Map<String, DNSEntry> cache;
    private final int maxSize;

    private int hits = 0;
    private int misses = 0;

    public DNSCacheSystem(int maxSize) {
        this.maxSize = maxSize;

        this.cache = new LinkedHashMap<>(16, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                return size() > DNSCacheSystem.this.maxSize;
            }
        };

        startCleanupThread();
    }

    // Resolve domain
    public synchronized String resolve(String domain) {

        long startTime = System.nanoTime();

        DNSEntry entry = cache.get(domain);

        if (entry != null) {
            if (!entry.isExpired()) {
                hits++;
                long timeTaken = System.nanoTime() - startTime;
                return "Cache HIT → " + entry.ipAddress +
                        " (retrieved in " + timeTaken / 1_000_000.0 + " ms)";
            } else {
                cache.remove(domain);
            }
        }

        // Cache miss
        misses++;
        String ipFromUpstream = queryUpstreamDNS(domain);

        DNSEntry newEntry = new DNSEntry(domain, ipFromUpstream, 5); // TTL = 5 sec
        cache.put(domain, newEntry);

        return "Cache MISS → Query upstream → " + ipFromUpstream + " (TTL: 5s)";
    }

    // Simulated upstream DNS query
    private String queryUpstreamDNS(String domain) {
        try {
            Thread.sleep(100); // simulate 100ms delay
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return "172.217." + new Random().nextInt(255) + "." + new Random().nextInt(255);
    }

    // Cleanup expired entries
    private void startCleanupThread() {
        Thread cleaner = new Thread(() -> {
            while (true) {
                synchronized (DNSCacheSystem.this) {
                    Iterator<Map.Entry<String, DNSEntry>> iterator = cache.entrySet().iterator();
                    while (iterator.hasNext()) {
                        if (iterator.next().getValue().isExpired()) {
                            iterator.remove();
                        }
                    }
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {}
            }
        });
        cleaner.setDaemon(true);
        cleaner.start();
    }

    // Cache statistics
    public String getCacheStats() {
        int total = hits + misses;
        double hitRate = total == 0 ? 0 : (hits * 100.0) / total;
        return "Hit Rate: " + hitRate + "%";
    }

    // Main
    public static void main(String[] args) throws InterruptedException {

        DNSCacheSystem dnsCache = new DNSCacheSystem(3);

        System.out.println(dnsCache.resolve("google.com"));
        System.out.println(dnsCache.resolve("google.com"));

        Thread.sleep(6000); // wait for expiry

        System.out.println(dnsCache.resolve("google.com"));

        System.out.println(dnsCache.getCacheStats());
    }
}