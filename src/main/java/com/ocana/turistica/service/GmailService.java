package com.ocana.turistica.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.util.Properties;

/**
 * Servicio para envío de emails usando Gmail SMTP
 */
@Slf4j
@Service
public class GmailService {

    @Value("${spring.mail.username:}")
    private String emailUsername;

    @Value("${spring.mail.password:}")
    private String emailPassword;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    private JavaMailSender getMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost("smtp.gmail.com");
        mailSender.setPort(587);
        mailSender.setUsername(emailUsername);
        mailSender.setPassword(emailPassword);

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.debug", "false");

        return mailSender;
    }

    /**
     * Envía email de verificación de cuenta
     */
    public void sendEmailVerification(String toEmail, String verificationToken) {
        if (emailUsername == null || emailUsername.isEmpty() ||
            emailPassword == null || emailPassword.isEmpty()) {
            log.warn("Gmail credentials not configured. Email not sent to: {}", toEmail);
            return;
        }

        try {
            String verificationUrl = frontendUrl + "/#/login?verify_token=" + verificationToken;
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(emailUsername);
            message.setTo(toEmail);
            message.setSubject("Verifica tu cuenta - Ocaña Turística");
            message.setText(buildEmailVerificationText(verificationUrl));

            getMailSender().send(message);
            log.info("Verification email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Error sending verification email to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Error sending email", e);
        }
    }

    /**
     * Envía email de restablecimiento de contraseña
     */
    public void sendPasswordReset(String toEmail, String resetToken) {
        if (emailUsername == null || emailUsername.isEmpty() ||
            emailPassword == null || emailPassword.isEmpty()) {
            log.warn("Gmail credentials not configured. Email not sent to: {}", toEmail);
            return;
        }

        try {
            String resetUrl = frontendUrl + "/reset-password?token=" + resetToken;
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(emailUsername);
            message.setTo(toEmail);
            message.setSubject("Restablece tu contraseña - Ocaña Turística");
            message.setText(buildPasswordResetText(resetUrl));

            getMailSender().send(message);
            log.info("Password reset email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Error sending password reset email to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Error sending email", e);
        }
    }

    /**
     * Envía email de bienvenida
     */
    public void sendWelcomeEmail(String toEmail, String userName) {
        if (emailUsername == null || emailUsername.isEmpty() ||
            emailPassword == null || emailPassword.isEmpty()) {
            log.warn("Gmail credentials not configured. Email not sent to: {}", toEmail);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(emailUsername);
            message.setTo(toEmail);
            message.setSubject("¡Bienvenido a Ocaña Turística!");
            message.setText(buildWelcomeText(userName));

            getMailSender().send(message);
            log.info("Welcome email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Error sending welcome email to {}: {}", toEmail, e.getMessage(), e);
            // No lanzar excepción para email de bienvenida (no crítico)
        }
    }

    private String buildEmailVerificationText(String verificationUrl) {
        return """
                ¡Bienvenido a Ocaña Turística!
                
                Gracias por registrarte en nuestra plataforma. Para completar tu registro, necesitas verificar tu dirección de email.
                
                Haz clic en el siguiente enlace para verificar tu cuenta:
                %s
                
                Este enlace expirará en 24 horas.
                
                Si no creaste esta cuenta, puedes ignorar este email.
                
                ---
                Descubre la belleza de Ocaña, Norte de Santander
                © 2024 Ocaña Turística. Todos los derechos reservados.
                """.formatted(verificationUrl);
    }

    private String buildPasswordResetText(String resetUrl) {
        return """
                Restablecimiento de Contraseña - Ocaña Turística
                
                Recibimos una solicitud para restablecer la contraseña de tu cuenta.
                
                Haz clic en el siguiente enlace para crear una nueva contraseña:
                %s
                
                IMPORTANTE:
                - Este enlace expirará en 1 hora por seguridad
                - Solo puedes usar este enlace una vez
                - Si no solicitaste este cambio, ignora este email
                
                ---
                © 2024 Ocaña Turística
                Si tienes problemas, contacta nuestro soporte
                """.formatted(resetUrl);
    }

    private String buildWelcomeText(String userName) {
        return """
                ¡Bienvenido a Ocaña Turística, %s! 🏛️
                
                ¡Nos emociona tenerte como parte de nuestra comunidad! Ahora puedes explorar todo lo que nuestra hermosa ciudad tiene para ofrecer.
                
                ¿Qué puedes hacer ahora?
                
                🗺️ Explora Lugares Turísticos
                Descubre los sitios más emblemáticos de Ocaña y sus alrededores
                
                🏨 Encuentra Hoteles
                Busca el alojamiento perfecto para tu estadía
                
                🍽️ Restaurantes Locales
                Prueba la deliciosa gastronomía local
                
                📅 Eventos y Festivales
                Mantente al día con los eventos culturales y festividades
                
                ⭐ Reseñas y Favoritos
                Comparte tu experiencia y guarda tus lugares favoritos
                
                ¡Comienza tu aventura ahora y descubre por qué Ocaña es conocida como la "Ciudad Madre"!
                
                ---
                © 2024 Ocaña Turística. Todos los derechos reservados.
                ¡Gracias por elegir Ocaña como tu próximo destino!
                """.formatted(userName);
    }
}