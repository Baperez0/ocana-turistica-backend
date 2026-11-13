package com.ocana.turistica.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class CloudinaryService {

    private static final Logger logger = LoggerFactory.getLogger(CloudinaryService.class);

    private static final Set<String> ALLOWED_IMAGE_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    @Autowired
    private Cloudinary cloudinary;

    /**
     * Sube una imagen a Cloudinary
     * @param file Archivo a subir
     * @param folder Carpeta en Cloudinary (ej: "avatars", "spots", "hotels")
     * @return URL segura de la imagen subida
     */
    public String uploadImage(MultipartFile file, String folder) throws IOException {
        try {
            logger.info("Iniciando subida de imagen - Carpeta: {}, Nombre archivo: {}, Tamaño: {} bytes",
                folder, file.getOriginalFilename(), file.getSize());

            // Validar que el archivo no esté vacío
            if (file.isEmpty()) {
                logger.error("El archivo está vacío");
                throw new IllegalArgumentException("El archivo está vacío");
            }

            // Validar tipo de archivo (solo imágenes)
            String contentType = file.getContentType();
            logger.info("Content-Type del archivo: {}", contentType);

            if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
                logger.error("Tipo de archivo inválido: {}", contentType);
                throw new IllegalArgumentException("El archivo debe ser una imagen");
            }

            // Verificar que Cloudinary esté inicializado
            if (cloudinary == null) {
                logger.error("Cloudinary no está inicializado");
                throw new IllegalStateException("Cloudinary no está configurado correctamente");
            }

            // Verificar configuración de Cloudinary
            Map config = cloudinary.config.asMap();
            String cloudName = (String) config.get("cloud_name");
            String apiKey = (String) config.get("api_key");
            
            if (cloudName == null || cloudName.trim().isEmpty()) {
                logger.error("Cloud name no configurado en Cloudinary");
                throw new IllegalStateException("Cloudinary cloud name no está configurado");
            }
            
            if (apiKey == null || apiKey.trim().isEmpty()) {
                logger.error("API key no configurado en Cloudinary");
                throw new IllegalStateException("Cloudinary API key no está configurado");
            }

            logger.info("Cloudinary configurado correctamente - Cloud: {}, API Key configurado",
                cloudName);

            // Generar nombre único para el archivo
            String publicId = folder + "/" + UUID.randomUUID().toString();
            logger.info("Public ID generado: {}", publicId);

            // Subir a Cloudinary
            logger.info("Subiendo archivo a Cloudinary...");
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap(
                            "public_id", publicId,
                            "folder", folder,
                            "resource_type", "image",
                            "quality", "auto"
                    ));

            // Verificar resultado
            if (uploadResult == null) {
                logger.error("Resultado de subida es null");
                throw new IOException("Error en la subida: resultado vacío");
            }

            // Retornar URL segura
            String secureUrl = (String) uploadResult.get("secure_url");
            if (secureUrl == null || secureUrl.trim().isEmpty()) {
                logger.error("URL segura no recibida en el resultado: {}", uploadResult);
                throw new IOException("Error en la subida: URL no recibida");
            }

            logger.info("Imagen subida exitosamente. URL: {}", secureUrl);
            return secureUrl;

        } catch (Exception e) {
            logger.error("Error al subir imagen a Cloudinary", e);
            logger.error("Detalle del error: {} - {}", e.getClass().getName(), e.getMessage());
            
            // Re-lanzar con más contexto
            if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
                throw e;
            } else {
                throw new IOException("Error al subir imagen a Cloudinary: " + e.getMessage(), e);
            }
        }
    }

    /**
     * Elimina una imagen de Cloudinary
     * @param imageUrl URL de la imagen a eliminar
     * @return true si se eliminó correctamente
     */
    public boolean deleteImage(String imageUrl) {
        try {
            // Extraer public_id de la URL
            String publicId = extractPublicIdFromUrl(imageUrl);
            if (publicId != null) {
                Map result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
                return "ok".equals(result.get("result"));
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Extrae el public_id de una URL de Cloudinary
     */
    private String extractPublicIdFromUrl(String imageUrl) {
        try {
            // URL ejemplo: https://res.cloudinary.com/demo/image/upload/v1234567890/folder/filename.jpg
            String[] parts = imageUrl.split("/upload/");
            if (parts.length > 1) {
                String pathWithVersion = parts[1];
                // Remover versión (v1234567890)
                String[] pathParts = pathWithVersion.split("/");
                if (pathParts.length > 1) {
                    // Reconstruir path sin versión y sin extensión
                    StringBuilder publicId = new StringBuilder();
                    for (int i = 1; i < pathParts.length; i++) {
                        if (i > 1) publicId.append("/");
                        publicId.append(pathParts[i]);
                    }
                    // Remover extensión
                    String result = publicId.toString();
                    int lastDot = result.lastIndexOf(".");
                    if (lastDot > 0) {
                        result = result.substring(0, lastDot);
                    }
                    return result;
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
