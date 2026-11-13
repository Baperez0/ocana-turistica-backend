package com.ocana.turistica.service;

import com.ocana.turistica.dto.*;
import com.ocana.turistica.dto.request.ForgotPasswordRequest;
import com.ocana.turistica.dto.request.ResetPasswordRequest;
import com.ocana.turistica.exception.BadRequestException;
import com.ocana.turistica.model.User;
import com.ocana.turistica.model.enums.UserRole;
import com.ocana.turistica.repository.UserRepository;
import com.ocana.turistica.security.JwtTokenProvider;
import com.ocana.turistica.security.RateLimitingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final EmailService emailService;
    private final RateLimitingService rateLimitingService;

    @Value("${security.email-verification-required:true}")
    private boolean emailVerificationRequired;

    @Value("${security.password-reset-token-expiry-hours:1}")
    private int passwordResetTokenExpiryHours;

    @Value("${security.email-verification-token-expiry-hours:24}")
    private int emailVerificationTokenExpiryHours;

    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().toLowerCase().trim();

        // Validar que el email no esté en uso
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("El email ya está registrado");
        }

        // Validar fuerza de la contraseña
        validatePasswordStrength(request.getPassword());

        // Crear nuevo usuario
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName().trim());
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        user.setRole(UserRole.USER);
        user.setIsActive(true);
        user.setIsVerified(!emailVerificationRequired); // Si no se requiere verificación, marcar como verificado

        // Generar token de verificación de email si es requerido
        if (emailVerificationRequired) {
            assignEmailVerificationToken(user);
        }

        User savedUser = userRepository.save(user);

        // Enviar email de verificación si es requerido
        if (emailVerificationRequired) {
            sendVerificationEmail(savedUser);
        }

        UserDTO userDTO = convertToDTO(savedUser);
        log.info("User registered successfully: {}", savedUser.getEmail());

        // Con verificación de email pendiente no se emiten tokens hasta verificar
        if (emailVerificationRequired) {
            return new AuthResponse(null, userDTO);
        }

        // Generar tokens JWT
        String accessToken = tokenProvider.generateTokenFromUsername(savedUser.getEmail());
        String refreshToken = tokenProvider.generateRefreshToken(savedUser.getEmail());

        AuthResponse response = new AuthResponse(accessToken, userDTO);
        response.setRefreshToken(refreshToken);
        return response;
    }

    public AuthResponse login(AuthRequest request) {
        String email = request.getEmail().toLowerCase().trim();

        // Buscar usuario por email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        // Verificar contraseña (única comparación)
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        // Verificar que el usuario esté activo
        if (!user.getIsActive()) {
            throw new BadRequestException("Cuenta desactivada. Contacta al administrador.");
        }

        // Verificar que el email esté verificado (si es requerido)
        if (emailVerificationRequired && !user.getIsVerified()) {
            throw new BadRequestException("Email no verificado. Revisa tu bandeja de entrada o solicita un nuevo enlace de verificación.");
        }

        // Generar tokens JWT
        String accessToken = tokenProvider.generateTokenFromUsername(email);
        String refreshToken = tokenProvider.generateRefreshToken(email);

        // Actualizar último login
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        UserDTO userDTO = convertToDTO(user);
        AuthResponse response = new AuthResponse(accessToken, userDTO);
        response.setRefreshToken(refreshToken);

        log.info("User logged in successfully: {}", email);
        return response;
    }

    public Map<String, String> logout(String username) {
        SecurityContextHolder.clearContext();
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Sesión cerrada exitosamente");
        
        log.info("User logged out: {}", username);
        return response;
    }

    public AuthResponse refreshToken(String refreshToken) {
        // Validar que sea un refresh token válido
        if (!tokenProvider.validateToken(refreshToken) || !tokenProvider.isRefreshToken(refreshToken)) {
            throw new BadRequestException("Refresh token inválido o expirado");
        }

        // Extraer email del refresh token
        String email = tokenProvider.getUsernameFromToken(refreshToken);

        // Verificar que el usuario aún exista y esté activo
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Usuario no encontrado"));

        if (!user.getIsActive()) {
            throw new BadRequestException("Cuenta desactivada");
        }

        // Generar nuevos tokens
        String newAccessToken = tokenProvider.generateTokenFromUsername(email);
        String newRefreshToken = tokenProvider.generateRefreshToken(email);

        UserDTO userDTO = convertToDTO(user);
        AuthResponse response = new AuthResponse(newAccessToken, userDTO);
        response.setRefreshToken(newRefreshToken);

        log.info("Tokens refreshed for user: {}", email);
        return response;
    }
    public Map<String, String> forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().toLowerCase().trim();
        
        // Buscar usuario (no revelar si existe o no por seguridad)
        User user = userRepository.findByEmail(email).orElse(null);

        boolean enviar = user != null && user.getIsActive();
        if (enviar && !rateLimitingService.tryConsumeEmail(email)) {
            log.warn("Límite de correos de recuperación alcanzado para una dirección; no se envía");
            enviar = false;
        }

        if (enviar) {
            // Generar token de reset
            String resetToken = UUID.randomUUID().toString();
            user.setPasswordResetToken(resetToken);
            user.setPasswordResetTokenExpiry(LocalDateTime.now().plusHours(passwordResetTokenExpiryHours));
            userRepository.save(user);

            // Enviar email de reset
            try {
                emailService.sendPasswordReset(email, resetToken);
                log.info("Password reset email sent to: {}", email);
            } catch (Exception e) {
                log.error("Error sending password reset email to {}: {}", email, e.getMessage());
            }
        }

        // Siempre devolver el mismo mensaje por seguridad
        Map<String, String> response = new HashMap<>();
        response.put("message", "Si tu email existe en nuestro sistema, recibirás un enlace para restablecer tu contraseña");
        return response;
    }

    @Transactional
    public Map<String, String> resetPassword(ResetPasswordRequest request) {
        // Buscar usuario por token de reset
        User user = userRepository.findByPasswordResetToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Token de restablecimiento inválido o expirado"));

        // Verificar que el token no haya expirado
        if (user.getPasswordResetTokenExpiry() == null ||
            user.getPasswordResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("El token de restablecimiento ha expirado");
        }

        // Validar nueva contraseña
        validatePasswordStrength(request.getNewPassword());

        // Actualizar contraseña y limpiar token
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Contraseña restablecida exitosamente");
        
        log.info("Password reset successfully for user: {}", user.getEmail());
        return response;
    }

    @Transactional
    public Map<String, String> verifyEmail(String token) {
        // Buscar usuario por token de verificación
        User user = userRepository.findByEmailVerificationToken(token)
                .orElseThrow(() -> new BadRequestException("Token de verificación inválido"));

        // Verificar que el token no haya expirado
        if (user.getEmailVerificationTokenExpiry() != null &&
            user.getEmailVerificationTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("El token de verificación ha expirado");
        }

        // Marcar email como verificado
        user.setIsVerified(true);
        user.setEmailVerifiedAt(LocalDateTime.now());
        user.setEmailVerificationToken(null);
        user.setEmailVerificationTokenExpiry(null);
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Email verificado exitosamente");
        
        log.info("Email verified successfully for user: {}", user.getEmail());
        return response;
    }

    public Map<String, String> resendVerificationEmail(String email) {
        String normalizedEmail = email.toLowerCase().trim();
        // Buscar usuario (no revelar si existe o no por seguridad)
        User user = userRepository.findByEmail(normalizedEmail).orElse(null);

        boolean enviar = user != null && !user.getIsVerified();
        if (enviar && !rateLimitingService.tryConsumeEmail(normalizedEmail)) {
            log.warn("Límite de correos de verificación alcanzado para una dirección; no se envía");
            enviar = false;
        }

        if (enviar) {
            assignEmailVerificationToken(user);
            userRepository.save(user);
            sendVerificationEmail(user);
        }

        // Siempre devolver el mismo mensaje por seguridad
        Map<String, String> response = new HashMap<>();
        response.put("message", "Si tu email existe y está pendiente de verificación, recibirás un nuevo enlace");
        return response;
    }

    private void assignEmailVerificationToken(User user) {
        user.setEmailVerificationToken(UUID.randomUUID().toString());
        user.setEmailVerificationTokenExpiry(LocalDateTime.now().plusHours(emailVerificationTokenExpiryHours));
    }

    private void sendVerificationEmail(User user) {
        try {
            emailService.sendEmailVerification(user.getEmail(), user.getEmailVerificationToken());
        } catch (Exception e) {
            log.error("Error sending verification email to {}: {}", user.getEmail(), e.getMessage());
            // No fallar la operación por error de email
        }
    }

    public UserDTO getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Usuario no encontrado"));

        return convertToDTO(user);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Usuario no encontrado"));
    }

    /**
     * Valida la fuerza de la contraseña (simplificado para desarrollo)
     */
    private void validatePasswordStrength(String password) {
        if (password == null || password.length() < 6) {
            throw new BadRequestException("La contraseña debe tener al menos 6 caracteres");
        }
        
        // Validaciones de complejidad deshabilitadas para desarrollo
        // Solo validamos longitud mínima
    }

    public UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setPhone(user.getPhone());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setRole(user.getRole().name());
        dto.setIsVerified(user.getIsVerified());
        dto.setIsActive(user.getIsActive());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setLastLoginAt(user.getLastLoginAt());
        return dto;
    }
}
