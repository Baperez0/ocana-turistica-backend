package com.ocana.turistica.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

@Configuration
@DependsOn("dotenvConfig")
public class CloudinaryConfig {

    private static final Logger logger = LoggerFactory.getLogger(CloudinaryConfig.class);

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${cloudinary.api-key:}")
    private String apiKey;

    @Value("${cloudinary.api-secret:}")
    private String apiSecret;

    @Bean
    public Cloudinary cloudinary() {
        logger.info("Configurando Cloudinary...");
        
        // Validar que las credenciales estén configuradas
        if (cloudName == null || cloudName.trim().isEmpty()) {
            logger.warn("CLOUDINARY_CLOUD_NAME no está configurado");
        } else {
            logger.info("Cloud Name configurado: {}", cloudName);
        }
        
        if (apiKey == null || apiKey.trim().isEmpty()) {
            logger.warn("CLOUDINARY_API_KEY no está configurado");
        } else {
            logger.info("API Key configurado: {}***", apiKey.substring(0, Math.min(4, apiKey.length())));
        }
        
        if (apiSecret == null || apiSecret.trim().isEmpty()) {
            logger.warn("CLOUDINARY_API_SECRET no está configurado");
        } else {
            logger.info("API Secret configurado: {}***", apiSecret.substring(0, Math.min(4, apiSecret.length())));
        }

        try {
            Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                    "cloud_name", cloudName,
                    "api_key", apiKey,
                    "api_secret", apiSecret,
                    "secure", true
            ));
            
            logger.info("Cloudinary configurado exitosamente");
            return cloudinary;
            
        } catch (Exception e) {
            logger.error("Error al configurar Cloudinary: {}", e.getMessage(), e);
            throw e;
        }
    }
}
