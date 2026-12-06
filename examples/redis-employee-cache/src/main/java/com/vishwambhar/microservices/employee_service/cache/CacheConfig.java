package com.vishwambhar.microservices.employee_service.cache;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.cache.BatchStrategies;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration(proxyBeanMethods = false)
@EnableCaching
class CacheConfig implements CachingConfigurer {
    private static final Logger log = LoggerFactory.getLogger(CacheConfig.class);
    private final CacheMetrics metrics;
    private final boolean failOpen;

    CacheConfig(CacheMetrics metrics, @Value("${lab.cache.fail-open}") boolean failOpen) {
        this.metrics = metrics;
        this.failOpen = failOpen;
    }

    @Bean
    RedisCacheManager redisCacheManager(RedisConnectionFactory factory,
                 @Value("${lab.cache.ttl-seconds}") long ttlSeconds) {
        if (ttlSeconds <= 0) throw new IllegalArgumentException("TTL must be positive");
        var defaults = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofSeconds(ttlSeconds))
            .disableCachingNullValues()
            .computePrefixWith(name -> "employee-lab:v2:" + name + ":")
            .serializeValuesWith(SerializationPair.fromSerializer(StringRedisSerializer.UTF_8));

        return RedisCacheManager.builder(RedisCacheWriter.nonLockingRedisCacheWriter(
                    factory, BatchStrategies.scan(100)))
            .cacheDefaults(defaults)
            .withCacheConfiguration(EmployeeDepartments.CACHE, defaults)
            .disableCreateOnMissingCache()
            .transactionAware()
            .enableStatistics()
            .build();
    }

    static boolean unavailable(RuntimeException ex) {
        return ex instanceof RedisConnectionFailureException || ex instanceof QueryTimeoutException;
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException ex, Cache cache, Object key) {
                metrics.getErrors.incrementAndGet();
                log.warn("cache_get_failed cache={} type={}", cache.getName(), ex.getClass().getSimpleName());
                if (!failOpen || !unavailable(ex)) throw ex;
            }

            @Override
            public void handleCachePutError(RuntimeException ex, Cache cache, Object key, Object value) {
                metrics.putErrors.incrementAndGet();
                log.warn("cache_fill_failed cache={} type={}", cache.getName(), ex.getClass().getSimpleName());
                if (!failOpen || !unavailable(ex)) throw ex;
            }

            @Override
            public void handleCacheEvictError(RuntimeException ex, Cache cache, Object key) {
                metrics.evictionErrors.incrementAndGet();
                log.error("cache_evict_failed cache={} source may already be committed", cache.getName());
                // Never silently hide a failed post-commit invalidation.
                throw ex;
            }

            @Override
            public void handleCacheClearError(RuntimeException ex, Cache cache) {
                metrics.evictionErrors.incrementAndGet();
                log.error("cache_clear_failed cache={}", cache.getName());
                throw ex;
            }
        };
    }
}
