package com.ocana.turistica.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Servicio para envío de emails usando Gmail SMTP
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final GmailService gmailService;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    /**
     * Envía email de verificación de cuenta
     */
    public void sendEmailVerification(String toEmail, String verificationToken) {
        gmailService.sendEmailVerification(toEmail, verificationToken);
        log.info("Email verification sent to: {}", toEmail);
    }

    /**
     * Envía email de restablecimiento de contraseña
     */
    public void sendPasswordReset(String toEmail, String resetToken) {
        gmailService.sendPasswordReset(toEmail, resetToken);
        log.info("Password reset email sent to: {}", toEmail);
    }

    /**
     * Envía email de bienvenida
     */
    public void sendWelcomeEmail(String toEmail, String userName) {
        try {
            gmailService.sendWelcomeEmail(toEmail, userName);
            log.info("Welcome email sent to: {}", toEmail);
        } catch (Exception e) {
            log.warn("Failed to send welcome email to: {} - {}", toEmail, e.getMessage());
        }
    }

}