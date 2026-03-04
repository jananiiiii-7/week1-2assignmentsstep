import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class DistributedRateLimiter {

    // Token Bucket class
    static class TokenBucket {
        private final int maxTokens;
        private final double refillRatePerMillis;

        private double currentTokens;
        private long lastRefillTime;

        public TokenBucket(int maxTokens, int refillPerHour) {
            this.maxTokens = maxTokens;
            this.currentTokens = maxTokens;
            this.refillRatePerMillis =
                    (double) refillPerHour / (60 * 60 * 1000);
            this.lastRefillTime = System.currentTimeMillis();
        }

        public synchronized boolean allowRequest() {

            refill();

            if (currentTokens >= 1) {
                currentTokens--;
                return true;
            }

            return false;
        }

        private void refill() {

            long now = System.currentTimeMillis();
            long elapsed = now - lastRefillTime;

            double tokensToAdd = elapsed * refillRatePerMillis;

            if (tokensToAdd > 0) {
                currentTokens = Math.min(maxTokens,
                        currentTokens + tokensToAdd);
                lastRefillTime = now;
            }
        }

        public synchronized int getRemainingTokens() {
            refill();
            return (int) currentTokens;
        }
    }

    private final ConcurrentHashMap<String, TokenBucket> clientBuckets;
    private final int limitPerHour = 1000;

    public DistributedRateLimiter() {
        clientBuckets = new ConcurrentHashMap<>();
    }

    public String checkRateLimit(String clientId) {

        TokenBucket bucket =
                clientBuckets.computeIfAbsent(
                        clientId,
                        id -> new TokenBucket(limitPerHour, limitPerHour)
                );

        boolean allowed = bucket.allowRequest();

        if (allowed) {
            return "Allowed (" +
                    bucket.getRemainingTokens() +
                    " requests remaining)";
        } else {
            return "Denied (0 requests remaining, retry later)";
        }
    }

    public String getRateLimitStatus(String clientId) {

        TokenBucket bucket = clientBuckets.get(clientId);

        if (bucket == null) {
            return "No usage yet.";
        }

        int remaining = bucket.getRemainingTokens();

        return "{used: " + (limitPerHour - remaining) +
                ", limit: " + limitPerHour + "}";
    }

    // Test
    public static void main(String[] args) {

        DistributedRateLimiter limiter =
                new DistributedRateLimiter();

        for (int i = 0; i < 1005; i++) {
            System.out.println(
                    limiter.checkRateLimit("abc123")
            );
        }

        System.out.println(
                limiter.getRateLimitStatus("abc123")
        );
    }
}