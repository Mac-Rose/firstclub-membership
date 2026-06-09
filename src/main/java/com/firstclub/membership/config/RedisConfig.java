package com.firstclub.membership.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;

/**
 * Redis cache configuration.
 * <p>
 * If a Redis connection is available, a {@link RedisCacheManager} is used
 * with JSON serialisation and a 1-hour TTL.  If Redis is unavailable
 * (e.g., local dev), the fallback bean creates an in-memory
 * {@link ConcurrentMapCacheManager} so the application still starts cleanly.
 */
@Slf4j
@Configuration
@Profile("!test")
public class RedisConfig {

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        try {
            // Test the connection
            connectionFactory.getConnection().ping();
            log.info("Redis connection established — using RedisCacheManager");

            RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                    .entryTtl(Duration.ofHours(1))
                    .serializeValuesWith(
                            RedisSerializationContext.SerializationPair
                                    .fromSerializer(new GenericJackson2JsonRedisSerializer())
                    )
                    .disableCachingNullValues();

            return RedisCacheManager.builder(connectionFactory)
                    .cacheDefaults(config)
                    .withCacheConfiguration("tiers",
                            config.entryTtl(Duration.ofHours(6)))      // tiers change rarely
                    .withCacheConfiguration("tierBenefits",
                            config.entryTtl(Duration.ofHours(6)))      // benefits change rarely
                    .withCacheConfiguration("plans",
                            config.entryTtl(Duration.ofHours(2)))      // plans change infrequently
                    .build();
        } catch (Exception e) {
            log.warn("Redis unavailable — falling back to in-memory ConcurrentMapCacheManager: {}", e.getMessage());
            return new ConcurrentMapCacheManager("tiers", "tierBenefits", "plans");
        }
    }
}
