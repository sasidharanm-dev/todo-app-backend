package com.sasidharan.todoapp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * Configures how Spring's cache abstraction talks to Redis.
 *
 * Why a TTL (time-to-live) matters: without one, cached entries live
 * forever, which means if something updates the database directly
 * (a migration script, another service, manual SQL) without going
 * through our @CacheEvict-annotated methods, the cache would silently
 * go stale forever. A 10-minute TTL acts as a safety net — even in
 * the worst case, the cache self-corrects within 10 minutes.
 *
 * The "primary" correctness mechanism is still explicit eviction
 * (see TaskService), TTL is the backstop, not the main strategy.
 */
@Configuration
public class RedisConfig implements CachingConfigurer {

    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        ObjectMapper objectMapper = JsonMapper.builder()
                .findAndAddModules() // registers the JavaTimeModule for LocalDateTime support
                .build();

        RedisCacheConfiguration cacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(CACHE_TTL)
                .disableCachingNullValues()
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new GenericJackson2JsonRedisSerializer(objectMapper)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(cacheConfig)
                .build();
    }
}
