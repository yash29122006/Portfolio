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

import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Configuration
public class RedisConfig {

    @Bean
    public CacheManager cacheManager(
            RedisConnectionFactory connectionFactory) {

        // Allow application classes and standard Java collection types.
        BasicPolymorphicTypeValidator typeValidator =
                BasicPolymorphicTypeValidator.builder()
                        .allowIfSubType("com.portfolio.yash.")
                        .allowIfSubType("java.util.")
                        .build();

        // Configure Redis JSON serializer with type information.
        GenericJacksonJsonRedisSerializer serializer =
                GenericJacksonJsonRedisSerializer.create(
                        builder -> builder.enableDefaultTyping(typeValidator)
                );

        RedisCacheConfiguration defaultConfig =
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(Duration.ofMinutes(30))
                        .disableCachingNullValues()
                        .serializeKeysWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(
                                                new StringRedisSerializer()
                                        )
                        )
                        .serializeValuesWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(serializer)
                        );

        // Individual cache configurations.
        Map<String, RedisCacheConfiguration> cacheConfigurations =
                new HashMap<>();

        cacheConfigurations.put(
                "projects",
                defaultConfig.entryTtl(Duration.ofMinutes(30))
        );

        cacheConfigurations.put(
                "skills",
                defaultConfig.entryTtl(Duration.ofHours(1))
        );

        cacheConfigurations.put(
                "experience",
                defaultConfig.entryTtl(Duration.ofHours(1))
        );

        cacheConfigurations.put(
                "education",
                defaultConfig.entryTtl(Duration.ofHours(1))
        );

        cacheConfigurations.put(
                "certifications",
                defaultConfig.entryTtl(Duration.ofHours(1))
        );

        cacheConfigurations.put(
                "portfolio",
                defaultConfig.entryTtl(Duration.ofHours(1))
        );

        cacheConfigurations.put(
                "socialLinks",
                defaultConfig.entryTtl(Duration.ofHours(1))
        );

        cacheConfigurations.put(
                "achievements",
                defaultConfig.entryTtl(Duration.ofHours(1))
        );

        cacheConfigurations.put(
                "academicDetails",
                defaultConfig.entryTtl(Duration.ofHours(1))
        );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
}