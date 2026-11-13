package com.ocana.turistica.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * Configuración para cargar variables de entorno desde archivo .env
 */
@Component("dotenvConfig")
@Configuration
public class DotenvConfig {

    private static final Logger logger = LoggerFactory.getLogger(DotenvConfig.class);

    @PostConstruct
    public void loadDotenv() {
        try {
            logger.info("Cargando variables de entorno desde .env...");
            
            Dotenv dotenv = Dotenv.configure()
                    .directory(".")  // Buscar .env en el directorio actual
                    .ignoreIfMalformed()
                    .ignoreIfMissing()
                    .load();

            // Cargar variables de entorno en el sistema
            dotenv.entries().forEach(entry -> {
                String key = entry.getKey();
                String value = entry.getValue();
                
                // Solo establecer si no existe ya como variable de sistema
                if (System.getProperty(key) == null && System.getenv(key) == null) {
                    System.setProperty(key, value);
                    
                    // Log solo para variables no sensibles
                    if (!key.contains("SECRET") && !key.contains("PASSWORD")) {
                        logger.debug("Variable cargada: {} = {}", key, value);
                    } else {
                        logger.debug("Variable cargada: {} = ***", key);
                    }
                } else {
                    logger.debug("Variable {} ya existe, no se sobrescribe", key);
                }
            });

            // Verificar variables críticas
            String jwtSecret = System.getProperty("JWT_SECRET");
            if (jwtSecret != null) {
                logger.info("JWT_SECRET cargado correctamente (longitud: {})", jwtSecret.length());
            } else {
                logger.warn("JWT_SECRET no encontrado en variables de entorno");
            }

            logger.info("Variables de entorno cargadas exitosamente desde .env");

        } catch (Exception e) {
            logger.warn("No se pudo cargar el archivo .env: {}", e.getMessage());
            logger.info("Continuando con variables de entorno del sistema...");
        }
    }
}