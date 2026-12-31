package io.joyoungc.infrastructure.cache;

import io.joyoungc.infrastructure.constant.Profiles;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;

import java.time.Duration;
import java.util.Map;

/***
 * Created by Aiden Jeong on 2021.11.14
 */
@Configuration
@EnableCaching
@Profile(Profiles.CACHE)
@EnableConfigurationProperties(ServerCacheProperties.class)
@RequiredArgsConstructor
public class ServerCacheConfig {

    private final ServerCacheProperties serverCacheProperties;

    /**
     * Spring Boot 가 기본적으로 RedisCacheManager 를 자동 설정
     * Bean 을 선언하여 직접 설정한 RedisCacheConfiguration 이 적용
     */
    @Bean
    @ConditionalOnBean(RedisConnectionFactory.class)
    public RedisCacheConfiguration cacheConfiguration() {
        return RedisCacheConfiguration
                .defaultCacheConfig()
                .disableCachingNullValues()
                .entryTtl(Duration.ofMinutes(serverCacheProperties.getDefaultExpireMinute()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(valueSerializer()));
    }

    /**
     * cacheName 별로 캐시 설정을 위해 RedisCacheManagerBuilderCustomizer 를 사용
     */
    @Bean
    @ConditionalOnBean(RedisConnectionFactory.class)
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
        Map<String, Integer> cacheNameMap = serverCacheProperties.getCacheMap();
        GenericJacksonJsonRedisSerializer valueSerializer =
                valueSerializer();
        return (builder) -> cacheNameMap.forEach(
                (string, integer) -> builder.withCacheConfiguration(string,
                        RedisCacheConfiguration
                                .defaultCacheConfig()
                                .disableCachingNullValues()
                                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(valueSerializer))
                                .entryTtl(Duration.ofMinutes(integer)))
        );
    }

    @Bean
    @ConditionalOnProperty(prefix = "spring.cache", name = "type", havingValue = "redis")
    public RedisConnectionFactory redisConnectionFactory(@Value("${spring.data.redis.host}") String redisHost,
                                                         @Value("${spring.data.redis.port}") int redisPort) {
        RedisStandaloneConfiguration standaloneConfig = new RedisStandaloneConfiguration(redisHost, redisPort);
//        standaloneConfig.setUsername(redisUsername);
//        standaloneConfig.setPassword(redisPassword);

        LettuceClientConfiguration clientConfig =
                LettuceClientConfiguration.builder().build();
        return new LettuceConnectionFactory(standaloneConfig, clientConfig);
    }

    @Bean
    @ConditionalOnMissingBean(RedisConnectionFactory.class)
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager concurrentMapCacheManager = new ConcurrentMapCacheManager();
        Map<String, Integer> cacheNameMap = serverCacheProperties.getCacheMap();
        concurrentMapCacheManager.setCacheNames(cacheNameMap.keySet());
        return concurrentMapCacheManager;
    }

    /**
     * 타입 정보를 함께 저장하되, 역직렬화는 프로젝트와 Java 기본 타입만 허용한다.
     */
    private GenericJacksonJsonRedisSerializer valueSerializer() {
        PolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("io.joyoungc.")
                .allowIfSubType("java.lang.")
                .allowIfSubType("java.math.")
                .allowIfSubType("java.time.")
                .allowIfSubType("java.util.")
                .build();
        return GenericJacksonJsonRedisSerializer.builder()
                .enableDefaultTyping(typeValidator)
                .customize(builder -> builder.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES))
                .build();
    }

}
