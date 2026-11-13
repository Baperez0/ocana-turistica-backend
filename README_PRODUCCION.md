# Backend Ocaña Turística - Despliegue en Producción

## Variables de Entorno Requeridas

Configura estas variables en Railway:

### Base de Datos (Supabase)
```
DATABASE_URL=postgresql://postgres:[PASSWORD]@[HOST]:[PORT]/postgres
DB_USERNAME=postgres
DB_PASSWORD=[tu_password]
```

### JWT (Generar secreto seguro)
```bash
# Generar JWT_SECRET seguro (64 caracteres)
openssl rand -base64 64
```

```
JWT_SECRET=[secreto_generado]
JWT_EXPIRATION=86400000
JWT_REFRESH_EXPIRATION=604800000
```

### URLs de la Aplicación
```
APP_BASE_URL=https://tu-app.railway.app
APP_FRONTEND_URL=https://tu-dominio.com
CORS_ORIGINS=https://tu-dominio.com,http://localhost:3000
```

### Cloudinary
```
CLOUDINARY_CLOUD_NAME=dknr83uat
CLOUDINARY_API_KEY=<TU_CLOUDINARY_API_KEY>
CLOUDINARY_API_SECRET=<TU_CLOUDINARY_API_SECRET>
```

### Gmail SMTP
```
GMAIL_USERNAME=<TU_CORREO>
GMAIL_APP_PASSWORD=<TU_PASSWORD>
```

### Spring Profile
```
SPRING_PROFILES_ACTIVE=prod
```

## Comandos de Despliegue

### Build Local
```bash
mvn clean package -DskipTests
```

### Ejecutar Localmente con Perfil de Producción
```bash
java -Dspring.profiles.active=prod -jar target/turistica-backend-1.0.0.jar
```

### Verificar Health
```bash
curl https://tu-app.railway.app/actuator/health
```

### Probar Login
```bash
curl -X POST https://tu-app.railway.app/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"<TU_CORREO>","password":"<TU_PASSWORD>"}'
```

## Estructura de Archivos

```
backend/
├── src/
│   └── main/
│       └── resources/
│           ├── application.properties          # Configuración base
│           ├── application-dev.properties      # Desarrollo
│           └── application-prod.properties     # Producción
├── railway.json                                # Configuración Railway
├── .gitignore                                  # Archivos ignorados
└── pom.xml                                     # Dependencias Maven
```

## Endpoints Principales

### Autenticación
- POST `/api/auth/register` - Registro de usuario
- POST `/api/auth/login` - Login
- POST `/api/auth/refresh` - Refrescar token
- POST `/api/auth/forgot-password` - Recuperar contraseña
- POST `/api/auth/reset-password` - Resetear contraseña
- GET `/api/auth/verify-email` - Verificar email

### Lugares Turísticos
- GET `/api/tourist-spots` - Listar lugares
- GET `/api/tourist-spots/{id}` - Detalle de lugar
- GET `/api/tourist-spots/search` - Buscar lugares
- GET `/api/tourist-spots/nearby` - Lugares cercanos
- GET `/api/tourist-spots/featured` - Lugares destacados

### Favoritos
- GET `/api/favorites` - Mis favoritos
- POST `/api/favorites/spots/{id}` - Agregar favorito
- DELETE `/api/favorites/spots/{id}` - Quitar favorito

### Reseñas
- GET `/api/reviews/spots/{id}` - Reseñas de un lugar
- POST `/api/reviews/spots/{id}` - Crear reseña
- PUT `/api/reviews/{id}` - Actualizar reseña
- DELETE `/api/reviews/{id}` - Eliminar reseña

### Usuario
- GET `/api/users/me` - Mi perfil
- PUT `/api/users/me` - Actualizar perfil
- GET `/api/users/me/favorites` - Mis favoritos
- GET `/api/users/me/reviews` - Mis reseñas
- GET `/api/users/me/visited` - Lugares visitados

### Monitoreo
- GET `/actuator/health` - Estado del servidor
- GET `/actuator/info` - Información de la app
- GET `/actuator/metrics` - Métricas

## Troubleshooting

### Error: "Connection refused"
- Verifica que DATABASE_URL esté correcta
- Verifica que Supabase esté activo
- Revisa los logs: `railway logs`

### Error: "JWT signature does not match"
- Verifica que JWT_SECRET sea el mismo en todas las instancias
- Regenera el secreto si es necesario

### Error: "CORS policy"
- Verifica CORS_ORIGINS incluya tu dominio frontend
- Asegúrate de incluir el protocolo (https://)

### Error: "Email sending failed"
- Verifica credenciales de Gmail
- Verifica que la contraseña de aplicación sea correcta
- Revisa que Gmail permita aplicaciones menos seguras

## Monitoreo

### Logs en Railway
```bash
railway logs --tail
```

### Métricas
- CPU: Monitorear en Railway Dashboard
- Memoria: Monitorear en Railway Dashboard
- Base de Datos: Monitorear en Supabase Dashboard

## Backup

### Base de Datos
Supabase hace backups automáticos diarios. Para backup manual:

```bash
# Desde Supabase Dashboard
# Settings → Database → Backup
```

## Actualizaciones

### Despliegue Automático
Railway despliega automáticamente cuando haces push a GitHub:

```bash
git add .
git commit -m "Update: descripción del cambio"
git push origin main
```

### Rollback
Si algo sale mal, puedes hacer rollback en Railway Dashboard:
- Ve a Deployments
- Selecciona un despliegue anterior
- Click en "Redeploy"

## Seguridad

### Checklist
- [ ] JWT_SECRET es seguro y único
- [ ] Contraseñas de base de datos son fuertes
- [ ] CORS está configurado correctamente
- [ ] SSL/HTTPS está activo
- [ ] Variables de entorno no están en el código
- [ ] .env está en .gitignore
- [ ] Rate limiting está activo
- [ ] Logs no muestran información sensible

## Soporte

Para problemas o preguntas:
1. Revisa los logs: `railway logs`
2. Verifica las variables de entorno
3. Consulta la documentación de Railway
4. Revisa el estado de Supabase

---

**Última actualización**: Enero 2026
