package com.nexora.bank.auth_service.security.rateLimitFilter;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@ConfigurationProperties(prefix = "rate-limit")
@Getter
@Setter
public class RateLimitBucketService {

    private int capacity;
    private int refillDurationSeconds;
    private int maxCacheSize;
    private int cacheEntryTtlMinutes;
    private int idleResetMinutes;
    private Cache<String, BucketEntry> cache;

    private record BucketEntry(Bucket bucket, long lastAccessMs) {
        BucketEntry withNow() {
            return new BucketEntry(bucket, System.currentTimeMillis());
        }
    }

    @PostConstruct
    public void initCache() {
        this.cache = Caffeine.newBuilder()
                .maximumSize(maxCacheSize)
                .expireAfterAccess(cacheEntryTtlMinutes, TimeUnit.MINUTES)
                .build();
    }

    public Bucket resolveBucket(String ip) {
        BucketEntry entry = cache.getIfPresent(ip);

        if (entry != null) {
            long idleMs = System.currentTimeMillis() - entry.lastAccessMs();
            long idleResetMs = idleResetMinutes * 60_000L;

            if (idleMs >= idleResetMs) {
                BucketEntry fresh = new BucketEntry(createNewBucket(), System.currentTimeMillis());
                cache.put(ip, fresh);
                return fresh.bucket();
            }

            cache.put(ip, entry.withNow());
            return entry.bucket();
        }

        BucketEntry fresh = new BucketEntry(createNewBucket(), System.currentTimeMillis());
        cache.put(ip, fresh);
        return fresh.bucket();
    }

    private Bucket createNewBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(capacity)
                .refillIntervally(capacity, Duration.ofSeconds(refillDurationSeconds))
                .build();

        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}
