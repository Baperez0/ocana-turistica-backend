package com.ocana.turistica.audit;

/**
 * Tipos de eventos de auditoría
 */
public enum AuditEventType {
    // Autenticación
    LOGIN_SUCCESS,
    LOGIN_FAILED,
    LOGOUT,
    PASSWORD_CHANGED,
    PASSWORD_RESET,
    EMAIL_VERIFIED,
    
    // Gestión de usuarios
    USER_REGISTERED,
    USER_UPDATED,
    USER_DEACTIVATED,
    USER_REACTIVATED,
    
    // Gestión de contenido
    CONTENT_CREATED,
    CONTENT_MODIFIED,
    CONTENT_DELETED,
    CONTENT_PUBLISHED,
    CONTENT_UNPUBLISHED,
    
    // Acceso a datos
    SENSITIVE_DATA_ACCESS,
    DATA_EXPORT,
    DATA_IMPORT,
    
    // Seguridad
    SECURITY_VIOLATION,
    RATE_LIMIT_EXCEEDED,
    UNAUTHORIZED_ACCESS_ATTEMPT,
    
    // Sistema
    SYSTEM_STARTUP,
    SYSTEM_SHUTDOWN,
    CONFIGURATION_CHANGED,
    
    // Favoritos y reseñas
    FAVORITE_ADDED,
    FAVORITE_REMOVED,
    REVIEW_CREATED,
    REVIEW_UPDATED,
    REVIEW_DELETED,
    
    // Archivos
    FILE_UPLOADED,
    FILE_DELETED,
    
    // Administración
    ADMIN_ACTION,
    BULK_OPERATION
}