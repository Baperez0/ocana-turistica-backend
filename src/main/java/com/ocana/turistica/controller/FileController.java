package com.ocana.turistica.controller;

import com.ocana.turistica.service.CloudinaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private static final Set<String> ALLOWED_FOLDERS =
            Set.of("general", "avatars", "spots", "hotels", "restaurants", "reviews");

    @Autowired
    private CloudinaryService cloudinaryService;

    /**
     * Sube una imagen a Cloudinary
     * @param file Archivo de imagen
     * @param folder Carpeta destino (avatars, spots, hotels, restaurants)
     * @return URL de la imagen subida
     */
    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "general") String folder) {

        if (!ALLOWED_FOLDERS.contains(folder)) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Carpeta no válida");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            // Validar tamaño del archivo (max 10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "El archivo no debe superar 10MB");
                return ResponseEntity.badRequest().body(error);
            }

            // Subir imagen
            String imageUrl = cloudinaryService.uploadImage(file, folder);

            // Retornar URL
            Map<String, String> response = new HashMap<>();
            response.put("url", imageUrl);
            response.put("message", "Imagen subida correctamente");

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al subir la imagen: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    /**
     * Elimina una imagen de Cloudinary
     * @param imageUrl URL de la imagen a eliminar
     * @return Confirmación de eliminación
     */
    @DeleteMapping("/delete")
    @PreAuthorize("hasAnyRole('ADMIN','BUSINESS_OWNER')")
    public ResponseEntity<Map<String, String>> deleteImage(@RequestParam("url") String imageUrl) {
        try {
            boolean deleted = cloudinaryService.deleteImage(imageUrl);

            Map<String, String> response = new HashMap<>();
            if (deleted) {
                response.put("message", "Imagen eliminada correctamente");
                return ResponseEntity.ok(response);
            } else {
                response.put("error", "No se pudo eliminar la imagen");
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al eliminar la imagen: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}
