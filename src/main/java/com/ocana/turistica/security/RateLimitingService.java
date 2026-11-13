package com.ocana.turistica.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servicio de Rate Limiting usando Bucket4j
 * Implementa el patrón Token Bucket para limitar requests por IP
 */
@Service
public class RateLimitingService {

    @Value("${rate-limit.requests-per-minute:60}")
    private int requestsPerMinute;

    @Value("${rate-limit.auth-requests-per-minute:5}")
    private int authRequestsPerMinute;

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();
    private final Map<String, Bucket> authCache = new ConcurrentHashMap<>();
    private final Map<String, Bucket> emailCache = new ConcurrentHashMap<>();

    /**
     * Verifica si una dirección de email puede recibir otro correo (3 por hora)
     */
    public boolean tryConsumeEmail(String email) {
        if (emailCache.size() > 10_000) emailCache.clear();
        return emailCache.computeIfAbsent(email, k -> createEmailBucket()).tryConsume(1);
    }

    /**
     * Verifica si una IP puede hacer un request general
     */
    public boolean tryConsume(String key) {
        return getBucket(key, requestsPerMinute).tryConsume(1);
    }

    /**
     * Verifica si una IP puede hacer un request de autenticación
     */
    public boolean tryConsumeAuth(String key) {
        return getAuthBucket(key, authRequestsPerMinute).tryConsume(1);
    }

    /**
     * Obtiene el bucket para requests generales
     */
    private Bucket getBucket(String key, int requestsPerMinute) {
        // shortcut: vaciar todo al pasar de 10.000 IP reinicia los contadores; cambiar a caché con expiración si hay tráfico real de ese tamaño
        if (cache.size() > 10_000) cache.clear();
        return cache.computeIfAbsent(key, k -> createBucket(requestsPerMinute));
    }

    /**
     * Obtiene el bucket para requests de autenticación
     */
    private Bucket getAuthBucket(String key, int requestsPerMinute) {
        if (authCache.size() > 10_000) authCache.clear();
        return authCache.computeIfAbsent(key, k -> createBucket(requestsPerMinute));
    }

    /**
     * Crea un nuevo bucket con la capacidad especificada
     */
    private Bucket createBucket(int requestsPerMinute) {
        Bandwidth limit = Bandwidth.classic(requestsPerMinute, Refill.intervally(requestsPerMinute, Duration.ofMinutes(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Crea un bucket de 3 correos por hora
     */
    private Bucket createEmailBucket() {
        Bandwidth limit = Bandwidth.classic(3, Refill.intervally(3, Duration.ofHours(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Obtiene el número de tokens disponibles para una IP
     */
    public long getAvailableTokens(String key) {
        return getBucket(key, requestsPerMinute).getAvailableTokens();
    }

    /**
     * Obtiene el número de tokens disponibles para autenticación
     */
    public long getAvailableAuthTokens(String key) {
        return getAuthBucket(key, authRequestsPerMinute).getAvailableTokens();
    }

    /**
     * Limpia el caché (útil para testing)
     */
    public void clearCache() {
        cache.clear();
        authCache.clear();
    }
}