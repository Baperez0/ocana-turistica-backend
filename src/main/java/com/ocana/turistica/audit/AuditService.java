package com.ocana.turistica.audit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Servicio de auditoría para registrar acciones importantes del sistema
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    @Value("${audit.enabled:true}")
    private boolean auditEnabled;

    /**
     * Registra un evento de auditoría
     */
    public void logEvent(AuditEventType eventType, String userId, String details, Map<String, Object> metadata) {
        if (!auditEnabled) {
            return;
        }

        AuditEvent event = AuditEvent.builder()
                .eventType(eventType)
                .userId(userId)
                .details(details)
                .metadata(metadata)
                .timestamp(LocalDateTime.now())
                .build();

        // Log estructurado para análisis
        log.info("AUDIT_EVENT: type={}, user={}, details={}, metadata={}, timestamp={}", 
                eventType, userId, details, metadata, event.getTimestamp());

        // Aquí se podría guardar en base de datos si se requiere persistencia
        // auditRepository.save(event);
    }

    /**
     * Registra login exitoso
     */
    public void logSuccessfulLogin(String userId, String ipAddress, String userAgent) {
        Map<String, Object> metadata = Map.of(
                "ipAddress", ipAddress,
                "userAgent", userAgent
        );
        logEvent(AuditEventType.LOGIN_SUCCESS, userId, "Usuario inició sesión exitosamente", metadata);
    }

    /**
     * Registra intento de login fallido
     */
    public void logFailedLogin(String email, String ipAddress, String reason) {
        Map<String, Object> metadata = Map.of(
                "email", email,
                "ipAddress", ipAddress,
                "reason", reason
        );
        logEvent(AuditEventType.LOGIN_FAILED, null, "Intento de login fallido", metadata);
    }

    /**
     * Registra registro de usuario
     */
    public void logUserRegistration(String userId, String email) {
        Map<String, Object> metadata = Map.of("email", email);
        logEvent(AuditEventType.USER_REGISTERED, userId, "Usuario registrado", metadata);
    }

    /**
     * Registra cambio de contraseña
     */
    public void logPasswordChange(String userId) {
        logEvent(AuditEventType.PASSWORD_CHANGED, userId, "Contraseña cambiada", Map.of());
    }

    /**
     * Registra restablecimiento de contraseña
     */
    public void logPasswordReset(String userId, String email) {
        Map<String, Object> metadata = Map.of("email", email);
        logEvent(AuditEventType.PASSWORD_RESET, userId, "Contraseña restablecida", metadata);
    }

    /**
     * Registra verificación de email
     */
    public void logEmailVerification(String userId, String email) {
        Map<String, Object> metadata = Map.of("email", email);
        logEvent(AuditEventType.EMAIL_VERIFIED, userId, "Email verificado", metadata);
    }

    /**
     * Registra creación de contenido
     */
    public void logContentCreation(String userId, String contentType, String contentId) {
        Map<String, Object> metadata = Map.of(
                "contentType", contentType,
                "contentId", contentId
        );
        logEvent(AuditEventType.CONTENT_CREATED, userId, "Contenido creado", metadata);
    }

    /**
     * Registra modificación de contenido
     */
    public void logContentModification(String userId, String contentType, String contentId) {
        Map<String, Object> metadata = Map.of(
                "contentType", contentType,
                "contentId", contentId
        );
        logEvent(AuditEventType.CONTENT_MODIFIED, userId, "Contenido modificado", metadata);
    }

    /**
     * Registra eliminación de contenido
     */
    public void logContentDeletion(String userId, String contentType, String contentId) {
        Map<String, Object> metadata = Map.of(
                "contentType", contentType,
                "contentId", contentId
        );
        logEvent(AuditEventType.CONTENT_DELETED, userId, "Contenido eliminado", metadata);
    }

    /**
     * Registra acceso a datos sensibles
     */
    public void logSensitiveDataAccess(String userId, String dataType, String reason) {
        Map<String, Object> metadata = Map.of(
                "dataType", dataType,
                "reason", reason
        );
        logEvent(AuditEventType.SENSITIVE_DATA_ACCESS, userId, "Acceso a datos sensibles", metadata);
    }

    /**
     * Registra violación de seguridad
     */
    public void logSecurityViolation(String userId, String violationType, String details) {
        Map<String, Object> metadata = Map.of(
                "violationType", violationType,
                "severity", "HIGH"
        );
        logEvent(AuditEventType.SECURITY_VIOLATION, userId, details, metadata);
    }
}