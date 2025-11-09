package com.kybodts.kybodts.config.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.lang.Nullable;

// 캐시 동작 중 예외가 발생해도 애플리케이션이 정상 동작하도록 예외 처리 핸들러 등록 (log.warn 만 남기고 넘어감).
// Spring Cache 추상 계층에서 캐시 작업 이 아닌 예외는 catch 하지 못 함. SerializationException 등.

@Slf4j
public class CustomCacheErrorHandler implements CacheErrorHandler {

    @Override
    public void handleCacheGetError(RuntimeException exception, Cache cache, @Nullable Object key) {
        log.warn("[Cache GET Error] key: {}, cache: {}, message: {}", key, cache.getName(), exception.getMessage());
    }

    @Override
    public void handleCachePutError(RuntimeException exception, Cache cache, @Nullable Object key, Object value) {
        log.warn("[Cache PUT Error] key: {}, value: {}, cache: {}, message: {}", key, value, cache.getName(),
                exception.getMessage());
    }

    @Override
    public void handleCacheEvictError(RuntimeException exception, Cache cache, @Nullable Object key) {
        log.warn("[Cache EVICT Error] key: {}, cache: {}, message: {}", key, cache.getName(), exception.getMessage());
    }

    @Override
    public void handleCacheClearError(RuntimeException exception, Cache cache) {
        log.warn("[Cache CLEAR Error] cache: {}, message: {}", cache.getName(), exception.getMessage());
    }
}
