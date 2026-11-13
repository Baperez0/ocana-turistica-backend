package com.ocana.turistica.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt) && !tokenProvider.isRefreshToken(jwt)) {
                String username = tokenProvider.getUsernameFromToken(jwt);

                if (StringUtils.hasText(username)) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    if (userDetails.isEnabled()) {
                        UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                            );

                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        String method = request.getMethod();
        
        // No aplicar filtro JWT a endpoints públicos
        if (path.startsWith("/actuator/health") ||
            path.startsWith("/actuator/info") ||
            path.startsWith("/api/auth/login") ||
            path.startsWith("/api/auth/register") ||
            path.startsWith("/api/auth/forgot-password") ||
            path.startsWith("/api/auth/reset-password") ||
            path.startsWith("/api/auth/verify-email") ||
            path.startsWith("/swagger-ui") ||
            path.startsWith("/v3/api-docs") ||
            path.startsWith("/webjars/")) {
            return true;
        }
        
        // Para peticiones GET, permitir solo endpoints específicos sin autenticación
        if ("GET".equals(method)) {
            // Endpoints públicos de lectura
            if (path.matches("/api/categories/?.*") ||
                path.matches("/api/spots/?$") ||  // Solo lista de spots
                path.matches("/api/spots/[^/]+/?$") ||  // Solo detalle de spot (no subrutas)
                path.matches("/api/spots/[^/]+/reviews.*") ||  // Reviews son públicas
                path.matches("/api/hotels/?$") ||
                path.matches("/api/hotels/[^/]+/?$") ||
                path.matches("/api/hotels/[^/]+/reviews.*") ||
                path.matches("/api/restaurants/?$") ||
                path.matches("/api/restaurants/[^/]+/?$") ||
                path.matches("/api/restaurants/[^/]+/reviews.*") ||
                path.matches("/api/events/?.*") ||
                path.matches("/api/search/?.*")) {
                return true;
            }
            
            // Favoritos REQUIEREN autenticación (no excluir del filtro)
            if (path.contains("/favorite")) {
                return false;
            }
        }
        
        return false;
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
