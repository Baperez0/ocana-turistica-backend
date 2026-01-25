@echo off
echo.
echo 🧪 Verificando configuracion de Gmail...
echo.

if "%GMAIL_USERNAME%"=="" (
    echo ❌ GMAIL_USERNAME no esta configurado
    echo 💡 Agrega GMAIL_USERNAME=usuario@example.com al archivo .env
) else (
    echo ✅ GMAIL_USERNAME configurado: %GMAIL_USERNAME%
)

if "%GMAIL_APP_PASSWORD%"=="" (
    echo ❌ GMAIL_APP_PASSWORD no esta configurado  
    echo 💡 Agrega GMAIL_APP_PASSWORD=tu_contraseña_de_aplicacion al archivo .env
) else (
    echo ✅ GMAIL_APP_PASSWORD configurado (oculto por seguridad)
)

echo.
echo 📋 Para probar el envio de emails:
echo 1. Edita el archivo .env con tus credenciales reales
echo 2. Ejecuta: mvn spring-boot:run
echo 3. Registra un nuevo usuario en la aplicacion
echo 4. Revisa los logs y tu bandeja de entrada
echo.
pause