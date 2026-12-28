package com.sparkroom.core.ratelimit;

/**
 * Custom Token Bucket Rate Limiter skeleton to protect chat rooms from message spam.
 *
 * <p>TODO (Week 3 - DSA &amp; Concurrency Practice):
 * Track per-key token buckets (e.g., userId -> Bucket{tokens, lastRefillNanos})
 * in a thread-safe structure, refilling tokens based on elapsed time up to {@code capacity}.
 */
public class TokenBucketRateLimiter {

    private final int capacity;
    private final double refillTokensPerSecond;

    public TokenBucketRateLimiter(int capacity, double refillTokensPerSecond) {
        if (capacity <= 0 || refillTokensPerSecond <= 0) {
            throw new IllegalArgumentException("Capacity and refill rate must be positive");
        }
        this.capacity = capacity;
        this.refillTokensPerSecond = refillTokensPerSecond;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getRefillTokensPerSecond() {
        return refillTokensPerSecond;
    }

    public boolean allowRequest(String key) {
        throw new UnsupportedOperationException("Implement Token Bucket allowRequest() in Week 3");
    }
}
