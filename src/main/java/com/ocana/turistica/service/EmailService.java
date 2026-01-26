package com.ocana.turistica.service;

/**
 * Interfaz para servicios de envío de emails
 */
public interface EmailService {

    /**
     * Envía email de verificación de cuenta
     * @param toEmail Email del destinatario
     * @param token Token de verificación
     */
    void sendEmailVerification(String toEmail, String token);

    /**
     * Envía email de restablecimiento de contraseña
     * @param toEmail Email del destinatario
     * @param token Token de restablecimiento
     */
    void sendPasswordReset(String toEmail, String token);

    /**
     * Envía email de bienvenida
     * @param toEmail Email del destinatario
     * @param userName Nombre del usuario
     */
    void sendWelcomeEmail(String toEmail, String userName);
}
