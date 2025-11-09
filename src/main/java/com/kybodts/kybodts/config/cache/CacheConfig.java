/*
 * [성능 최적화] Redis Cache 설정
 *
 * 자주 조회되지만 변경은 거의 없는 템플릿 관련 데이터를 캐싱하여 DB 부하를 줄이고
 * API 응답 속도를 향상시키기 위한 Redis 캐시 설정입니다.
 *
 * 주요 특징:
 * 1. DTO 타입별 직렬화(Serializer) 설정: 각 DTO에 최적화된 Jackson2JsonRedisSerializer를 적용하여,
 *    타입 정보가 소실되지 않도록 했습니다. (Generic Type 문제 해결)
 * 2. 캐시 키별 설정 분리: 'templateTree:iso27001:detail' 과 같이 캐시 키(value)별로
 *    다른 직렬화/역직렬화 설정을 적용하여 유연성을 높였습니다.
 * 3. 커스텀 에러 핸들러: 캐시 관련 오류(Redis 서버 다운 등)가 발생하더라도,
 *    실제 DB 조회를 통해 서비스가 중단 없이 동작하도록 CustomCacheErrorHandler를 구현했습니다.
 */
package com.kybodts.kybodts.config.cache;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kybodts.kybodts.dto.compliance.ComplianceDetailResponseDto;
import com.kybodts.kybodts.dto.compliance.FirstLevelDto;
import com.kybodts.kybodts.dto.compliance.TemplateTreeResponseDto;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;

@Configuration
@EnableCaching
public class CacheConfig {

    // TTL 제거 → 사실상 영구 캐싱. 필요시 주석 해제하여 TTL 적용 가능
    // private final Duration TIME_TO_LIVE = Duration.ofHours(24);

    @Bean
    public RedisCacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {

        // 1. ObjectMapper 준비
        ObjectMapper objectMapper = createObjectMapper();

        // 2. DTO 타입별 JavaType 생성
        JavaTypes javaTypes = createJavaTypes(objectMapper);

        // 3. 타입별 Serializer 생성
        Serializers serializers = createSerializers(objectMapper, javaTypes);

        // 4. 캐시 키별 RedisCacheConfiguration 설정
        Map<String, RedisCacheConfiguration> cacheConfigs = createCacheConfigs(serializers);

        // 5. 기본 설정 (fallback 용)
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                //.entryTtl(TIME_TO_LIVE)
                .disableCachingNullValues();

        // 6. RedisCacheManager 생성 및 설정 적용
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }

    // 캐시 동작 중 예외가 발생해도 애플리케이션이 정상 동작하도록 예외 처리 핸들러 등록 (log.warn 만 남기고 넘어감).
    // Spring Cache 추상 계층에서 캐시 작업 이 아닌 예외는 catch 하지 못 함. SerializationException 등.
    @Bean
    public CacheErrorHandler cacheErrorHandler() {
        return new CustomCacheErrorHandler();
    }

    // Redis 직렬화를 위한 ObjectMapper 설정
    private ObjectMapper createObjectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule()) // 날짜 타입 지원
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS) // 날짜를 문자열로 저장
                .setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY); // private 필드도 직렬화
    }

    // DTO 타입을 Redis 직렬화를 위한 JavaType 으로 변환
    private JavaTypes createJavaTypes(ObjectMapper objectMapper) {
        TypeFactory tf = objectMapper.getTypeFactory();
        return new JavaTypes(
                tf.constructType(ComplianceDetailResponseDto.class),
                tf.constructType(TemplateTreeResponseDto.class),
                tf.constructCollectionType(List.class, FirstLevelDto.class)
        );
    }

    // JavaType 을 바탕으로 Jackson2JsonRedisSerializer 생성
    private Serializers createSerializers(ObjectMapper mapper, JavaTypes types) {
        return new Serializers(
                new Jackson2JsonRedisSerializer<>(mapper, types.detailType()),
                new Jackson2JsonRedisSerializer<>(mapper, types.treeAllType()),
                new Jackson2JsonRedisSerializer<>(mapper, types.listType())
        );
    }

    // 캐시 키별 설정 적용 (직렬화기 + TTL 등)
    private Map<String, RedisCacheConfiguration> createCacheConfigs(Serializers serializers) {
        RedisCacheConfiguration baseConfig = RedisCacheConfiguration.defaultCacheConfig()
                // .entryTtl(TIME_TO_LIVE) // 필요 시 TTL 추가
                .disableCachingNullValues();

        Map<String, RedisCacheConfiguration> configs = new HashMap<>();
        configs.put("templateTree:iso27001:detail", baseConfig.serializeValuesWith(serializers.detailPair()));
        configs.put("templateTree:iso27001:all", baseConfig.serializeValuesWith(serializers.treeAllPair()));
        configs.put("templateTree:iso27001:firstLevelList",
                baseConfig.serializeValuesWith(serializers.listFirstPair()));
        configs.put("templateTree:isms_p:detail", baseConfig.serializeValuesWith(serializers.detailPair()));
        configs.put("templateTree:isms_p:all", baseConfig.serializeValuesWith(serializers.treeAllPair()));
        configs.put("templateTree:isms_p:firstLevelList", baseConfig.serializeValuesWith(serializers.listFirstPair()));
        return configs;
    }

    // record: DTO별 JavaType 묶음
    private record JavaTypes(JavaType detailType, JavaType treeAllType, JavaType listType) {

    }

    // record: 각 타입별 Serializer + SerializationPair 반환 메서드
    private record Serializers(
            RedisSerializer<Object> detail,
            RedisSerializer<Object> treeAll,
            RedisSerializer<Object> listFirst
    ) {

        RedisSerializationContext.SerializationPair<Object> detailPair() {
            return RedisSerializationContext.SerializationPair.fromSerializer(detail);
        }

        RedisSerializationContext.SerializationPair<Object> treeAllPair() {
            return RedisSerializationContext.SerializationPair.fromSerializer(treeAll);
        }

        RedisSerializationContext.SerializationPair<Object> listFirstPair() {
            return RedisSerializationContext.SerializationPair.fromSerializer(listFirst);
        }
    }
}
