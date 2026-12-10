<h1 align="center">🗺️ Ocaña Turística — Backend</h1>

<p align="center">API REST de la app de turismo de Ocaña, Norte de Santander (Colombia): lugares, hoteles, restaurantes, eventos, reseñas y favoritos.</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.2-6DB33F?style=flat-square&logo=springboot&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql&logoColor=white" />
  <img src="https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white" />
  <img src="https://img.shields.io/badge/JWT-000000?style=flat-square&logo=jsonwebtokens&logoColor=white" />
  <img src="https://img.shields.io/badge/Cloudinary-3448C5?style=flat-square&logo=cloudinary&logoColor=white" />
</p>

<p align="center">📱 App móvil: <a href="https://github.com/Baperez0/ocana-turistica-frontend">ocana-turistica-frontend</a></p>

---

## ✨ Funcionalidades

| | |
|---|---|
| 🔐 **Autenticación** | Registro, login, refresh token, verificación de email y recuperación de contraseña (JWT + BCrypt) |
| 📍 **Lugares turísticos** | Listado, detalle, búsqueda, destacados y cercanos por geolocalización |
| 🏨 **Hoteles y restaurantes** | Catálogo con horarios, imágenes y reseñas |
| 🎉 **Eventos** | Próximos eventos turísticos |
| ⭐ **Usuarios** | Reseñas, favoritos, lugares visitados, estadísticas y avatar |
| 🖼️ **Imágenes** | Subida a Cloudinary |
| 🛡️ **Seguridad** | Rate limiting con Bucket4j + Redis, CORS configurable, auditoría de eventos |

## 🧰 Stack

Java 17 · Spring Boot 3.2 (Web, Data JPA, Security, Validation, Actuator) · PostgreSQL · Redis · jjwt · Bucket4j · Cloudinary · Resend / Gmail SMTP · Firebase Admin · springdoc-openapi (Swagger) · Lombok

## 🚀 Ejecutar en local

**Requisitos:** JDK 17+, Maven 3.8+, PostgreSQL 16, Redis.

```bash
git clone https://github.com/Baperez0/ocana-turistica-backend.git
cd ocana-turistica-backend
cp .env.example .env      # completa tus valores
mvn spring-boot:run
```

La API queda en `http://localhost:8080/api` y la documentación Swagger en `http://localhost:8080/swagger-ui.html`.

### Variables de entorno

| Variable | Descripción |
|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL |
| `JWT_SECRET` | **Obligatoria.** Clave para firmar tokens (genera una con `openssl rand -base64 64`) |
| `JWT_EXPIRATION`, `JWT_REFRESH_EXPIRATION` | Duración de tokens (ms) |
| `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` | Almacenamiento de imágenes |
| `GMAIL_USERNAME`, `GMAIL_APP_PASSWORD` / `RESEND_API_KEY` | Envío de correos |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` | Rate limiting |
| `APP_BASE_URL`, `APP_FRONTEND_URL`, `CORS_ORIGINS` | URLs y CORS |

Ver `.env.example` para la lista completa.

## 🔌 Endpoints principales

Base: `/api`

| Recurso | Rutas |
|---|---|
| Auth | `POST /auth/register` · `/auth/login` · `/auth/refresh-token` · `/auth/forgot-password` · `/auth/reset-password` · `GET /auth/verify-email` |
| Lugares | `GET /spots` · `/spots/{id}` · `/spots/search` · `/spots/nearby` · `/spots/featured` |
| Hoteles / Restaurantes | `GET /hotels` · `/restaurants` (mismas variantes que lugares) |
| Eventos | `GET /events` · `/events/upcoming` |
| Usuario | `GET /users/me` · `/users/me/favorites` · `/users/me/reviews` · `/users/me/stats` |
| Búsqueda | `GET /search` |

## 📦 Despliegue

Compila con `mvn clean package -DskipTests` y ejecuta con el perfil `prod`:

```bash
java -jar target/turistica-backend-1.0.0.jar --spring.profiles.active=prod
```

Incluye `railway.json` para desplegar en Railway. Guía detallada en [`README_PRODUCCION.md`](README_PRODUCCION.md).
