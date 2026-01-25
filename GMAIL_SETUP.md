# 📧 Configuración de Gmail para Envío de Emails

Esta guía te ayudará a configurar Gmail como servicio de email principal para la aplicación.

## 🚀 Configuración de Gmail SMTP

### Paso 1: Habilitar 2FA en Gmail
1. Ve a [myaccount.google.com](https://myaccount.google.com)
2. Selecciona **Seguridad** en el panel izquierdo
3. En "Iniciar sesión en Google", haz clic en **Verificación en 2 pasos**
4. Sigue las instrucciones para habilitar 2FA

### Paso 2: Generar Contraseña de Aplicación
1. Ve a [myaccount.google.com/apppasswords](https://myaccount.google.com/apppasswords)
2. Selecciona **Correo** y **Otro (nombre personalizado)**
3. Escribe "Ocana Turistica Backend"
4. Haz clic en **Generar**
5. **Guarda la contraseña de 16 caracteres** que aparece

### Paso 3: Configurar Variables de Entorno
Agrega estas variables a tu archivo `.env`:

```bash
# Gmail SMTP Configuration
GMAIL_USERNAME=usuario@example.com
GMAIL_APP_PASSWORD=abcd efgh ijkl mnop
```

⚠️ **Importante**: Usa la contraseña de aplicación de 16 caracteres, NO tu contraseña normal de Gmail.

## 🔧 Cómo Funciona

El sistema usa Gmail SMTP como servicio principal de email para:

1. **Verificación de cuenta** al registrarse
2. **Restablecimiento de contraseña** 
3. **Email de bienvenida** (opcional)
4. **Logs informativos** para saber el estado de los envíos

## 📝 Ejemplo de Configuración Completa

```bash
# En tu archivo .env
GMAIL_USERNAME=usuario@example.com
GMAIL_APP_PASSWORD=abcd efgh ijkl mnop
APP_FRONTEND_URL=http://localhost:3000
```

## 🧪 Probar la Configuración

1. Inicia el backend
2. Registra un nuevo usuario
3. Revisa los logs para ver si el email se envió correctamente
4. Verifica tu bandeja de entrada

## 🔍 Logs de Ejemplo

```
INFO  - Verification email sent to: user@example.com
INFO  - Password reset email sent to: user@example.com
INFO  - Welcome email sent to: user@example.com
```

Si las credenciales no están configuradas:
```
WARN  - Gmail credentials not configured. Email not sent to: user@example.com
```

## ⚠️ Consideraciones de Seguridad

- **Nunca** commits las credenciales reales al repositorio
- Usa variables de entorno para todas las configuraciones sensibles
- La contraseña de aplicación es específica para esta app
- Puedes revocar la contraseña de aplicación en cualquier momento

## 🚀 Para Producción

Para producción, puedes seguir usando Gmail o considerar:
- **Amazon SES** (integración con AWS)
- **Mailgun** (alternativa robusta)
- **SendGrid** (si necesitas volumen muy alto)

Gmail es perfecto para desarrollo, pruebas y aplicaciones de tamaño mediano.

## 📞 Soporte

Si tienes problemas:
1. Verifica que 2FA esté habilitado
2. Confirma que la contraseña de aplicación sea correcta
3. Revisa los logs del backend para errores específicos
4. Asegúrate de que las variables de entorno estén cargadas correctamente