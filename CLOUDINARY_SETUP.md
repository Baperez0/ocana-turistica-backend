# Configuración de Cloudinary - Ocaña Turística

## ¿Qué es Cloudinary?

Cloudinary es un servicio en la nube para gestión de imágenes y videos que permite:
- Subir, almacenar y entregar imágenes de forma optimizada
- Transformaciones automáticas (redimensionado, compresión, formato)
- CDN global para entrega rápida
- URLs seguras y optimizadas

## Configuración Actual

### 1. Credenciales en `.env`
```bash
# Cloudinary (Configuración de prueba)
CLOUDINARY_CLOUD_NAME=dknr83uat
CLOUDINARY_API_KEY=***REMOVED***
CLOUDINARY_API_SECRET=***REMOVED***
```

### 2. Configuración en `application.properties`
```properties
# Cloudinary Configuration (USAR VARIABLES DE ENTORNO)
cloudinary.cloud-name=${CLOUDINARY_CLOUD_NAME:}
cloudinary.api-key=${CLOUDINARY_API_KEY:}
cloudinary.api-secret=${CLOUDINARY_API_SECRET:}
```

### 3. Bean de Configuración (`CloudinaryConfig.java`)
- Inicializa el cliente de Cloudinary con las credenciales
- Habilita HTTPS por defecto
- Incluye logging para debugging

## Cómo Obtener Credenciales Propias

### Paso 1: Crear Cuenta en Cloudinary
1. Ve a [https://cloudinary.com](https://cloudinary.com)
2. Haz clic en "Sign Up Free"
3. Completa el registro con tu email

### Paso 2: Obtener Credenciales
1. Una vez registrado, ve al Dashboard
2. En la sección "Account Details" encontrarás:
   - **Cloud name**: Tu identificador único
   - **API Key**: Clave pública
   - **API Secret**: Clave privada (mantener secreta)

### Paso 3: Configurar en el Proyecto
1. Edita el archivo `.env` en la carpeta `backend`
2. Reemplaza las credenciales:
```bash
CLOUDINARY_CLOUD_NAME=tu_cloud_name
CLOUDINARY_API_KEY=tu_api_key
CLOUDINARY_API_SECRET=tu_api_secret
```

## Funcionalidades Implementadas

### 1. Subida de Avatares
- **Endpoint**: `POST /api/users/me/avatar/upload`
- **Carpeta**: `avatars/`
- **Límite**: 5MB por archivo
- **Formatos**: Imágenes (JPEG, PNG, GIF, WebP)

### 2. Fallback a Almacenamiento Local
Si Cloudinary falla, el sistema automáticamente:
1. Guarda la imagen localmente en `uploads/avatars/`
2. Genera una URL local: `http://localhost:8080/uploads/avatars/filename.jpg`
3. Continúa funcionando sin interrupciones

### 3. Optimizaciones Automáticas
- **Calidad**: `auto` (Cloudinary optimiza automáticamente)
- **Formato**: `auto` (Convierte al mejor formato para el navegador)
- **HTTPS**: Todas las URLs son seguras

## Testing

### Probar Configuración
```bash
# Ejecutar test de Cloudinary
.\test_cloudinary.ps1
```

### Probar Subida de Avatar
1. Inicia sesión en la aplicación
2. Ve a "Editar Perfil"
3. Selecciona una imagen
4. Verifica en los logs del backend si usa Cloudinary o almacenamiento local

## Logs y Debugging

### Logs de Cloudinary
```
INFO  - Configurando Cloudinary...
INFO  - Cloud Name configurado: tu_cloud_name
INFO  - API Key configurado: 1769***
INFO  - API Secret configurado: xDda***
INFO  - Cloudinary configurado exitosamente
```

### Logs de Subida Exitosa
```
INFO  - Iniciando subida de imagen - Carpeta: avatars, Nombre archivo: avatar.jpg, Tamaño: 245760 bytes
INFO  - Cloudinary configurado correctamente - Cloud: tu_cloud_name, API Key: 1769***
INFO  - Subiendo archivo a Cloudinary...
INFO  - Imagen subida exitosamente. URL: https://res.cloudinary.com/tu_cloud_name/image/upload/v1234567890/avatars/uuid.jpg
```

### Logs de Error (Fallback a Local)
```
ERROR - Error al subir imagen a Cloudinary: Invalid API credentials
INFO  - Usando almacenamiento local como respaldo...
INFO  - Archivo guardado en: uploads/avatars/uuid.jpg
INFO  - URL pública generada: http://localhost:8080/uploads/avatars/uuid.jpg
```

## Solución de Problemas

### Error: "Invalid API credentials"
- Verifica que las credenciales en `.env` sean correctas
- Asegúrate de no tener espacios extra en las variables
- Confirma que el archivo `.env` esté en la carpeta `backend`

### Error: "Cloud name not configured"
- Verifica que `CLOUDINARY_CLOUD_NAME` esté definido en `.env`
- Reinicia el backend después de cambiar `.env`

### Error: "Network timeout"
- Verifica tu conexión a internet
- Cloudinary puede estar temporalmente no disponible
- El sistema usará almacenamiento local automáticamente

### Las imágenes no se muestran
- Si usas Cloudinary: Verifica que la URL sea accesible en el navegador
- Si usas almacenamiento local: Asegúrate de que el backend esté corriendo
- Verifica que la configuración de CORS permita el dominio del frontend

## Ventajas de Cloudinary vs Local

### Cloudinary ✅
- CDN global (carga más rápida)
- Optimización automática de imágenes
- Transformaciones en tiempo real
- Backup automático
- Escalabilidad ilimitada

### Almacenamiento Local ⚠️
- Funciona sin internet
- Sin costos adicionales
- Control total de los archivos
- Limitado por espacio en disco
- Sin optimizaciones automáticas

## Recomendaciones

### Para Desarrollo
- Usar las credenciales de prueba actuales
- Activar logs detallados para debugging
- Probar ambos modos (Cloudinary y local)

### Para Producción
- Crear cuenta propia de Cloudinary
- Configurar variables de entorno en el servidor
- Monitorear uso y límites de Cloudinary
- Configurar backup automático

### Seguridad
- Nunca commitear credenciales en el código
- Usar variables de entorno siempre
- Rotar credenciales periódicamente
- Configurar restricciones de dominio en Cloudinary