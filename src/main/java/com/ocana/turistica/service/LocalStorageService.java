package com.ocana.turistica.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Servicio de almacenamiento local para desarrollo
 * Guarda archivos en el sistema de archivos local en lugar de Cloudinary
 */
@Service
public class LocalStorageService {

    private static final Logger logger = LoggerFactory.getLogger(LocalStorageService.class);

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    private static final String UPLOAD_DIR = "uploads";

    /**
     * Sube una imagen al almacenamiento local
     * @param file Archivo a subir
     * @param folder Carpeta donde guardar (ej: "avatars", "spots")
     * @return URL pública de la imagen
     */
    public String uploadImage(MultipartFile file, String folder) throws IOException {
        try {
            logger.info("Iniciando subida local - Carpeta: {}, Nombre archivo: {}, Tamaño: {} bytes",
                folder, file.getOriginalFilename(), file.getSize());

            // Validar que el archivo no esté vacío
            if (file.isEmpty()) {
                logger.error("El archivo está vacío");
                throw new IllegalArgumentException("El archivo está vacío");
            }

            // Validar tipo de archivo (solo imágenes)
            String contentType = file.getContentType();
            logger.info("Content-Type del archivo: {}", contentType);

            if (contentType == null || !contentType.startsWith("image/")) {
                logger.error("Tipo de archivo inválido: {}", contentType);
                throw new IllegalArgumentException("El archivo debe ser una imagen");
            }

            // Crear directorio si no existe
            Path uploadPath = Paths.get(UPLOAD_DIR, folder);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                logger.info("Directorio creado: {}", uploadPath);
            }

            // Generar nombre único para el archivo
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;
            logger.info("Nombre de archivo generado: {}", filename);

            // Guardar archivo
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("Archivo guardado en: {}", filePath.toAbsolutePath());

            // Generar URL pública
            String publicUrl = baseUrl + "/" + UPLOAD_DIR + "/" + folder + "/" + filename;
            logger.info("URL pública generada: {}", publicUrl);

            return publicUrl;

        } catch (Exception e) {
            logger.error("Error al subir imagen localmente", e);
            logger.error("Detalle del error: {} - {}", e.getClass().getName(), e.getMessage());
            throw e;
        }
    }

    /**
     * Elimina una imagen del almacenamiento local
     * @param imageUrl URL de la imagen a eliminar
     * @return true si se eliminó correctamente
     */
    public boolean deleteImage(String imageUrl) {
        try {
            // Extraer path relativo de la URL
            String relativePath = imageUrl.replace(baseUrl + "/", "");
            Path filePath = Paths.get(relativePath);

            if (Files.exists(filePath)) {
                Files.delete(filePath);
                logger.info("Imagen eliminada: {}", filePath);
                return true;
            } else {
                logger.warn("Archivo no encontrado: {}", filePath);
                return false;
            }
        } catch (Exception e) {
            logger.error("Error al eliminar imagen: {}", e.getMessage());
            return false;
        }
    }
}
