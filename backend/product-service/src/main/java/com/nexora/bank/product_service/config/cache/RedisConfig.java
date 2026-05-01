package com.nexora.bank.product_service.config.cache;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static com.nexora.bank.product_service.common.constants.product.ProductCacheConstants.ALL_SIMS;
import static com.nexora.bank.product_service.common.constants.product.ProductCacheConstants.SIM_BY_ID;

@Slf4j
@Configuration
@EnableCaching
@ConfigurationProperties(prefix = "cache.ttl")
@Getter
@Setter
@RequiredArgsConstructor
public class RedisConfig {

    private int defaultMinutes;
    private int allSimsMinutes;
    private int simByIdMinutes;
    private Map<String, Integer> configs = new HashMap<>();
    private final ObjectMapper objectMapper;

    /**
     * Handles automatic serialization/deserialization and TTL management for cached data.
     * <p>Method explanation:
     * <p>- {@code entryTtl(Duration.ofMinutes(15))}: Set the DEFAULT time-to-live (TTL) for cache entries to 15 minutes.
     * <p>- {@code disableCachingNullValues()}: Prevents null results from being stored in Redis.
     * <p>- {@code serializeKeysWith()}: Serializes cache keys as plain strings for readability and easy debugging via Redis CLI.
     * <p>- {@code serializeValuesWith()}: Serializes values as JSON with embedded @class type metadata for deserialization. Renaming/moving the class will invalidate existing cached data.
     * <p>- {@code Map<String, RedisCacheConfiguration>}: Defines per-cache custom configurations & overrides the default TTL for specific caches.
     */
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(defaultMinutes))
                .disableCachingNullValues()
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(RedisSerializer.string())
                )
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(RedisSerializer.json())
                );

        Map<String, RedisCacheConfiguration> cacheConfigs = configs.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> defaultConfig.entryTtl(Duration.ofMinutes(entry.getValue()))
                ));

        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }

    /**
     * Used for custom Redis operations (e.g. token blacklisting, session management, or manual key-value storage) using Key-Value pairs stored as plain strings:
     * <p>- <b>Key</b>: A string identifier used to locate data in Redis (e.g. "product:1").
     * <p>- <b>Value</b>: The string data stored for that key (e.g. { "id": 1, "name": "iPhone" }).
     * <p>{@code @Cacheable} follows Redis Key format: {@code <cacheName>::<generatedKey>} (e.g. "productById::1").
     */
    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        return template;
    }

    /**
     * <p>Test Redis connection. If successful, return response: {@code PONG}.
     * <p>Currently, this feature only runs in {@code dev} environment.
     */
    @Bean
    @Profile("dev")
    public CommandLineRunner testRedisConnection(RedisConnectionFactory factory) {
        return args -> {
            try {
                String pong = factory.getConnection().ping();
                log.info("Redis connection successful! Response: {}", pong);
            } catch (Exception e) {
                log.error("Redis connection failed: {}", e.getMessage());
                log.error("Make sure Redis is running on the configured host/port");
            }
        };
    }
}