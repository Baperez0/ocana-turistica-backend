package com.ocana.turistica.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ocana.turistica.exception.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro de Rate Limiting que se ejecuta antes de los controladores
 * Limita el número de requests por IP usando el patrón Token Bucket
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitingFilter extends OncePerRequestFilter {

    private final RateLimitingService rateLimitingService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String clientIp = getClientIp(request);
        String requestUri = request.getRequestURI();

        // Aplicar rate limiting más estricto para endpoints de autenticación
        boolean isAuthEndpoint = isAuthEndpoint(requestUri);
        boolean allowed;

        if (isAuthEndpoint) {
            allowed = rateLimitingService.tryConsumeAuth(clientIp);
            if (!allowed) {
                log.warn("Rate limit exceeded for auth endpoint. IP: {}, URI: {}", clientIp, requestUri);
            }
        } else {
            allowed = rateLimitingService.tryConsume(clientIp);
            if (!allowed) {
                log.warn("Rate limit exceeded for general endpoint. IP: {}, URI: {}", clientIp, requestUri);
            }
        }

        if (!allowed) {
            handleRateLimitExceeded(response, request);
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Obtiene la IP real del cliente considerando proxies y load balancers
     */
    private String getClientIp(HttpServletRequest request) {
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        // El último valor de X-Forwarded-For lo añade el proxy; el primero lo puede inventar el cliente
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            String[] ips = xForwardedFor.split(",");
            String last = ips.length > 0 ? ips[ips.length - 1].trim() : "";
            if (!last.isEmpty()) {
                return last;
            }
        }

        return request.getRemoteAddr();
    }

    /**
     * Verifica si el endpoint es de autenticación
     */
    private boolean isAuthEndpoint(String requestUri) {
        return requestUri.startsWith("/api/auth/login") ||
               requestUri.startsWith("/api/auth/register") ||
               requestUri.startsWith("/api/auth/forgot-password") ||
               requestUri.startsWith("/api/auth/reset-password");
    }

    /**
     * Maneja la respuesta cuando se excede el rate limit
     */
    private void handleRateLimitExceeded(HttpServletResponse response, HttpServletRequest request) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.TOO_MANY_REQUESTS.value(),
                "Too Many Requests",
                "Rate limit exceeded. Please try again later.",
                request.getRequestURI()
        );

        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }

    /**
     * No aplicar rate limiting a endpoints estáticos y de salud
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator/health") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/favicon.ico");
    }
}