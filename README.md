# Backend Ocaña Turística

API REST para la aplicación móvil de turismo en Ocaña, Norte de Santander.

## Tecnologías

- **Java 17**
- **Spring Boot 3.2.0**
- **PostgreSQL 16**
- **JWT Authentication**
- **Cloudinary** (almacenamiento de imágenes)
- **Gmail SMTP** (envío de emails)

## Características

- ✅ Autenticación con JWT
- ✅ Gestión de lugares turísticos
- ✅ Sistema de favoritos
- ✅ Reseñas y calificaciones
- ✅ Lugares visitados
- ✅ Búsqueda y filtros
- ✅ Geolocalización
- ✅ Verificación de email
- ✅ Recuperación de contraseña

## Requisitos Locales

- Java JDK 17+
- Maven 3.8+
- PostgreSQL 16

## Instalación Local

```bash
# Clonar repositorio
git clone https://github.com/TU_USUARIO/ocana-turistica-backend.git
cd ocana-turistica-backend

# Configurar variables de entorno
cp .env.example .env
# Editar .env con tus credenciales

# Compilar
mvn clean package

# Ejecutar
mvn spring-boot:run
```

## Variables de Entorno

Ver archivo `.env.example` para la lista completa de variables requeridas.

## Endpoints Principales

### Autenticación
- `POST /api/auth/register` - Registro
- `POST /api/auth/login` - Login
- `POST /api/auth/refresh` - Refrescar token

### Lugares Turísticos
- `GET /api/tourist-spots` - Listar lugares
- `GET /api/tourist-spots/{id}` - Detalle
- `GET /api/tourist-spots/search` - Buscar
- `GET /api/tourist-spots/nearby` - Cercanos

### Favoritos
- `GET /api/favorites` - Mis favoritos
- `POST /api/favorites/spots/{id}` - Agregar
- `DELETE /api/favorites/spots/{id}` - Quitar

### Reseñas
- `GET /api/reviews/spots/{id}` - Listar
- `POST /api/reviews/spots/{id}` - Crear
- `PUT /api/reviews/{id}` - Actualizar
- `DELETE /api/reviews/{id}` - Eliminar

## Documentación API

Una vez ejecutando, accede a:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health Check: `http://localhost:8080/actuator/health`

## Despliegue en Producción

Ver [README_PRODUCCION.md](README_PRODUCCION.md) para instrucciones detalladas.

## Licencia

Privado - Todos los derechos reservados

## Contacto

Para soporte o consultas sobre el proyecto.
