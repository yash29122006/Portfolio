package com.portfolio.yash.config;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public CacheManager cacheManager(
            RedisConnectionFactory connectionFactory) {

        RedisCacheConfiguration defaultConfig =
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(Duration.ofMinutes(30))
                        .disableCachingNullValues()
                        .serializeKeysWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(new StringRedisSerializer()))
                        .serializeValuesWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(
                                                GenericJacksonJsonRedisSerializer.create(
                                                        builder -> {}
                                                )
                                        ));

        Map<String, RedisCacheConfiguration> cacheConfigurations =
                new HashMap<>();

        cacheConfigurations.put("projects",
                defaultConfig.entryTtl(Duration.ofMinutes(30)));

        cacheConfigurations.put("skills",
                defaultConfig.entryTtl(Duration.ofHours(1)));

        cacheConfigurations.put("experience",
                defaultConfig.entryTtl(Duration.ofHours(1)));

        cacheConfigurations.put("education",
                defaultConfig.entryTtl(Duration.ofHours(1)));

        cacheConfigurations.put("certifications",
                defaultConfig.entryTtl(Duration.ofHours(1)));

        cacheConfigurations.put("portfolio",
                defaultConfig.entryTtl(Duration.ofHours(1)));

        cacheConfigurations.put("socialLinks",
                defaultConfig.entryTtl(Duration.ofHours(1)));

        cacheConfigurations.put("achievements",
                defaultConfig.entryTtl(Duration.ofHours(1)));

        cacheConfigurations.put("academicDetails",
                defaultConfig.entryTtl(Duration.ofHours(1)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
}