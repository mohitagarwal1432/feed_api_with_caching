package com.enbraun.assignment.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisCacheUtils {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    private final long LOCK_EXPIRATION_IN_SECS = 10L;
    private final long THREAD_SLEEP_IN_MS = 50L;

    public <T> T get(String key, Class<T> clazz, long ttlSeconds, CacheLoader<T> loader) {
        T cached = getFromCache(key, clazz);
        if (cached != null) {
            log.info("Cache hit for key: {}", key);
            return cached;
        }
        log.info("Cache miss for key: {}", key);

        String lockKey = key + "::lock";
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(lockKey, true, LOCK_EXPIRATION_IN_SECS, TimeUnit.SECONDS);
        if (Boolean.TRUE.equals(acquired)) {
            try {
                cached = getFromCache(key, clazz);
                if (cached != null) return cached;

                log.info("Fetching data for key: {}", key);
                cached = loader.load();
                log.info("Data fetched for key: {}", key);

                long ttl = ttlSeconds + new Random().nextInt((int)(ttlSeconds * 0.1)); // ±10%
                set(key, cached, ttl);

            } finally {
                redisTemplate.delete(lockKey); // Release lock
            }
            return cached;
        } else {
            log.info("Waiting for lock release for key: " + key);
           for(long i = THREAD_SLEEP_IN_MS; i < LOCK_EXPIRATION_IN_SECS * 1000; i += THREAD_SLEEP_IN_MS) {
               cached = getFromCache(key, clazz);
               if (cached != null) {
                   log.info("Lock released and cache populated for key: {}", key);
                   return cached;
               }

               try {
                   Thread.sleep(THREAD_SLEEP_IN_MS);
               } catch (InterruptedException e) {
                   Thread.currentThread().interrupt(); // restore interrupt status
               }
           }
            log.info("Lock wait timeout. Loading data for key: {}", key);
            cached = loader.load();
            log.info("Data fetched for key {} after lock timeout: ", key);
            long ttl = ttlSeconds + new Random().nextInt((int)(ttlSeconds * 0.1));
            set(key, cached, ttl);
            return cached;
        }
    }

    public void set(String key, Object value, long ttlSeconds) {
        redisTemplate.opsForValue().set(key, value, Duration.ofSeconds(ttlSeconds));
    }

    private <T> T getFromCache(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) return null;
        return objectMapper.convertValue(value, clazz);
    }

    @FunctionalInterface
    public interface CacheLoader<T> {
        T load();
    }
}
