package com.ocana.turistica.service;

import com.resend.*;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Primary
public class ResendEmailService implements EmailService {

    private final Resend resend;
    
    @Value("${app.frontend-url}")
    private String frontendUrl;
    
    @Value("${resend.from-email:onboarding@resend.dev}")
    private String fromEmail;
    
    @Value("${resend.from-name:Ocaña Turística}")
    private String fromName;

    public ResendEmailService(@Value("${resend.api-key}") String apiKey) {
        this.resend = new Resend(apiKey);
    }

    @Override
    public void sendEmailVerification(String toEmail, String token) {
        // Usar deep link para abrir la app directamente
        String verificationUrl = "ocanaturistica://verify-email?token=" + token;
        
        String htmlContent = buildEmailVerificationHtml(verificationUrl);
        
        CreateEmailOptions params = CreateEmailOptions.builder()
                .from(fromName + " <" + fromEmail + ">")
                .to(toEmail)
                .subject("Verifica tu cuenta - Ocaña Turística")
                .html(htmlContent)
                .build();

        try {
            CreateEmailResponse response = resend.emails().send(params);
            log.info("Verification email sent successfully to {} with ID: {}", toEmail, response.getId());
        } catch (ResendException e) {
            log.error("Error sending verification email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Error al enviar email de verificación", e);
        }
    }

    @Override
    public void sendPasswordReset(String toEmail, String token) {
        // Usar deep link para abrir la app directamente
        String resetUrl = "ocanaturistica://reset-password?token=" + token;
        
        String htmlContent = buildPasswordResetHtml(resetUrl);
        
        CreateEmailOptions params = CreateEmailOptions.builder()
                .from(fromName + " <" + fromEmail + ">")
                .to(toEmail)
                .subject("Restablece tu contraseña - Ocaña Turística")
                .html(htmlContent)
                .build();

        try {
            CreateEmailResponse response = resend.emails().send(params);
            log.info("Password reset email sent successfully to {} with ID: {}", toEmail, response.getId());
        } catch (ResendException e) {
            log.error("Error sending password reset email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Error al enviar email de restablecimiento", e);
        }
    }

    @Override
    public void sendWelcomeEmail(String toEmail, String userName) {
        String htmlContent = buildWelcomeEmailHtml(userName);
        
        CreateEmailOptions params = CreateEmailOptions.builder()
                .from(fromName + " <" + fromEmail + ">")
                .to(toEmail)
                .subject("¡Bienvenido a Ocaña Turística!")
                .html(htmlContent)
                .build();

        try {
            CreateEmailResponse response = resend.emails().send(params);
            log.info("Welcome email sent successfully to {} with ID: {}", toEmail, response.getId());
        } catch (ResendException e) {
            log.error("Error sending welcome email to {}: {}", toEmail, e.getMessage());
            // No lanzar excepción para emails de bienvenida
        }
    }

    private String buildEmailVerificationHtml(String verificationUrl) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 30px; text-align: center; border-radius: 10px 10px 0 0;">
                    <h1 style="color: white; margin: 0;">Ocaña Turística</h1>
                </div>
                <div style="background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px;">
                    <h2 style="color: #667eea;">Verifica tu cuenta</h2>
                    <p>¡Gracias por registrarte en Ocaña Turística!</p>
                    <p>Para completar tu registro, por favor verifica tu dirección de email haciendo clic en el botón de abajo:</p>
                    <div style="text-align: center; margin: 30px 0;">
                        <a href="%s" style="background: #667eea; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; display: inline-block;">Verificar Email</a>
                    </div>
                    <p style="color: #666; font-size: 14px;">Si no creaste esta cuenta, puedes ignorar este email.</p>
                    <p style="color: #666; font-size: 14px;">Este enlace expirará en 24 horas.</p>
                </div>
                <div style="text-align: center; margin-top: 20px; color: #999; font-size: 12px;">
                    <p>© 2026 Ocaña Turística. Todos los derechos reservados.</p>
                </div>
            </body>
            </html>
            """.formatted(verificationUrl);
    }

    private String buildPasswordResetHtml(String resetUrl) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 30px; text-align: center; border-radius: 10px 10px 0 0;">
                    <h1 style="color: white; margin: 0;">Ocaña Turística</h1>
                </div>
                <div style="background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px;">
                    <h2 style="color: #667eea;">Restablece tu contraseña</h2>
                    <p>Recibimos una solicitud para restablecer la contraseña de tu cuenta.</p>
                    <p>Haz clic en el botón de abajo para crear una nueva contraseña:</p>
                    <div style="text-align: center; margin: 30px 0;">
                        <a href="%s" style="background: #667eea; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; display: inline-block;">Restablecer Contraseña</a>
                    </div>
                    <p style="color: #666; font-size: 14px;">Si no solicitaste restablecer tu contraseña, puedes ignorar este email.</p>
                    <p style="color: #666; font-size: 14px;">Este enlace expirará en 1 hora.</p>
                </div>
                <div style="text-align: center; margin-top: 20px; color: #999; font-size: 12px;">
                    <p>© 2026 Ocaña Turística. Todos los derechos reservados.</p>
                </div>
            </body>
            </html>
            """.formatted(resetUrl);
    }

    private String buildWelcomeEmailHtml(String userName) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
            </head>
            <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 30px; text-align: center; border-radius: 10px 10px 0 0;">
                    <h1 style="color: white; margin: 0;">¡Bienvenido a Ocaña Turística!</h1>
                </div>
                <div style="background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px;">
                    <h2 style="color: #667eea;">Hola %s,</h2>
                    <p>¡Gracias por unirte a Ocaña Turística!</p>
                    <p>Estamos emocionados de tenerte con nosotros. Ahora puedes:</p>
                    <ul style="color: #666;">
                        <li>Descubrir lugares turísticos increíbles</li>
                        <li>Guardar tus sitios favoritos</li>
                        <li>Dejar reseñas y calificaciones</li>
                        <li>Explorar eventos y actividades</li>
                    </ul>
                    <div style="text-align: center; margin: 30px 0;">
                        <a href="%s" style="background: #667eea; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; display: inline-block;">Explorar Ahora</a>
                    </div>
                </div>
                <div style="text-align: center; margin-top: 20px; color: #999; font-size: 12px;">
                    <p>© 2026 Ocaña Turística. Todos los derechos reservados.</p>
                </div>
            </body>
            </html>
            """.formatted(userName, frontendUrl);
    }
}