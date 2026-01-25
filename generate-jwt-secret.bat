@echo off
REM Script para generar un JWT secret seguro en Windows
REM Uso: generate-jwt-secret.bat

echo 🔐 Generando JWT Secret seguro...
echo.

REM Verificar si OpenSSL está disponible
where openssl >nul 2>nul
if %errorlevel% neq 0 (
    echo ❌ OpenSSL no está instalado o no está en el PATH
    echo.
    echo 📥 Para instalar OpenSSL:
    echo 1. Descarga desde: https://slproweb.com/products/Win32OpenSSL.html
    echo 2. O instala Git for Windows que incluye OpenSSL
    echo 3. O usa WSL: wsl openssl rand -base64 32
    echo.
    pause
    exit /b 1
)

REM Generar secret de 256 bits (32 bytes) en base64
for /f %%i in ('openssl rand -base64 32') do set JWT_SECRET=%%i

echo ✅ JWT Secret generado:
echo JWT_SECRET=%JWT_SECRET%
echo.

REM Crear archivo .env si no existe
if not exist .env (
    echo 📝 Creando archivo .env...
    copy .env.example .env >nul
    echo ✅ Archivo .env creado desde .env.example
) else (
    echo ⚠️  El archivo .env ya existe
)

echo.
echo 🔧 Para usar este secret:
echo 1. Copia la línea JWT_SECRET de arriba
echo 2. Pégala en tu archivo .env
echo 3. Reemplaza la línea JWT_SECRET existente
echo.
echo ⚠️  IMPORTANTE: Nunca compartas este secret en repositorios públicos
echo 🔒 Guárdalo de forma segura en tu sistema de gestión de secretos
echo.
pause