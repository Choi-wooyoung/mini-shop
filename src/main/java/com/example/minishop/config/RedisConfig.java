package com.example.minishop.config;

import com.example.minishop.dto.ProductResponse;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;
import java.util.Map;

// [STEP 4-2 | 추가]

// @EnableCaching:
// Spring의 캐싱 기능을 활성화한다.
// @Cacheable, @CacheEvict 사용 가능

@Configuration
@EnableCaching
public class RedisConfig {

    @Bean
    public RedisCacheManager cacheManager(
            RedisConnectionFactory connectionFactory) {

        // RedisConnectionFactory:
        // Redis 서버와의 연결을 관리하는 객체

        // RedisCacheConfiguration:
        // Redis에 캐시를 저장하는 방법을 설정하는 객체

        RedisCacheConfiguration config =
                RedisCacheConfiguration.defaultCacheConfig()

                        // entryTtl():
                        // 캐시 데이터의 유효기간을 설정
                        // 60초가 지나면 자동으로 만료
                        .entryTtl(Duration.ofSeconds(60))

                        // null 값은 캐시에 저장하지 않음
                        .disableCachingNullValues()

                        // 캐시 이름 앞에 프로젝트 이름 추가
                        .prefixCacheNameWith("mini-shop:");

        // JacksonJsonRedisSerializer:
        // ProductResponse 객체를 JSON으로 변환하여 저장
        // 조회할 때 다시 ProductResponse 객체로 변환

        RedisCacheConfiguration productConfig =
                config.serializeValuesWith(
                        RedisSerializationContext.SerializationPair
                                .fromSerializer(
                                        new JacksonJsonRedisSerializer<>(
                                                ProductResponse.class
                                        )
                                )
                );

        // RedisCacheManager:
        // Redis에 저장되는 캐시를 관리하는 객체

        return RedisCacheManager.builder(connectionFactory)

                // 기본 캐시 설정 적용
                .cacheDefaults(config)

                // Map.of():
                // 캐시 이름과 해당 캐시 설정을 연결
                .withInitialCacheConfigurations(
                        Map.of("products", productConfig)
                )

                // 지정하지 않은 캐시의 자동 생성 방지
                .disableCreateOnMissingCache()

                // transactionAware():
                // 진행 중인 트랜잭션이 성공한 후
                // 캐시 저장 및 삭제 작업을 반영
                .transactionAware()

                .build();
    }
}