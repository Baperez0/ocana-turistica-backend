package com.ocana.turistica.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuración de caché con Redis
 * NOTA: Redis está deshabilitado. Para habilitar, descomentar @EnableCaching y el método cacheManager
 */
@Configuration
// @EnableCaching // Deshabilitado temporalmente para pruebas locales sin Redis
public class CacheConfig {

    // Deshabilitado mientras Redis no esté disponible
    /*
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10)) // TTL por defecto: 10 minutos
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));

        // Configuraciones específicas por caché
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // Categorías - caché por 1 hora (cambian poco)
        cacheConfigurations.put("categories", defaultConfig.entryTtl(Duration.ofHours(1)));
        
        // Lugares turísticos - caché por 30 minutos
        cacheConfigurations.put("tourist-spots", defaultConfig.entryTtl(Duration.ofMinutes(30)));
        
        // Hoteles y restaurantes - caché por 30 minutos
        cacheConfigurations.put("hotels", defaultConfig.entryTtl(Duration.ofMinutes(30)));
        cacheConfigurations.put("restaurants", defaultConfig.entryTtl(Duration.ofMinutes(30)));
        
        // Eventos - caché por 15 minutos (pueden cambiar más frecuentemente)
        cacheConfigurations.put("events", defaultConfig.entryTtl(Duration.ofMinutes(15)));
        
        // Búsquedas - caché por 5 minutos
        cacheConfigurations.put("search-results", defaultConfig.entryTtl(Duration.ofMinutes(5)));
        
        // Estadísticas - caché por 1 hora
        cacheConfigurations.put("statistics", defaultConfig.entryTtl(Duration.ofHours(1)));

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
    */
}