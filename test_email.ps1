# Script para probar la configuración de email con Gmail
# Ejecutar desde el directorio backend

Write-Host "🧪 Probando configuración de Gmail..." -ForegroundColor Green

# Verificar que las variables de entorno estén configuradas
if (-not $env:GMAIL_USERNAME) {
    Write-Host "❌ GMAIL_USERNAME no está configurado" -ForegroundColor Red
    Write-Host "💡 Agrega GMAIL_USERNAME=usuario@example.com a tu archivo .env" -ForegroundColor Yellow
}

if (-not $env:GMAIL_APP_PASSWORD) {
    Write-Host "❌ GMAIL_APP_PASSWORD no está configurado" -ForegroundColor Red
    Write-Host "💡 Agrega GMAIL_APP_PASSWORD=tu_contraseña_de_aplicacion a tu archivo .env" -ForegroundColor Yellow
}

if ($env:GMAIL_USERNAME -and $env:GMAIL_APP_PASSWORD) {
    Write-Host "✅ Variables de Gmail configuradas correctamente" -ForegroundColor Green
    Write-Host "📧 Gmail: $env:GMAIL_USERNAME" -ForegroundColor Cyan
} else {
    Write-Host "⚠️  Gmail no está configurado completamente" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "🚀 Para probar el envío de emails:" -ForegroundColor Green
Write-Host "1. Inicia el backend: mvn spring-boot:run" -ForegroundColor White
Write-Host "2. Registra un nuevo usuario en la aplicación" -ForegroundColor White
Write-Host "3. Revisa los logs y tu bandeja de entrada" -ForegroundColor White
Write-Host ""
Write-Host "📋 Logs importantes a buscar:" -ForegroundColor Green
Write-Host "- 'Verification email sent to: [email]'" -ForegroundColor White
Write-Host "- 'Gmail credentials not configured'" -ForegroundColor White
Write-Host "- 'Error sending email'" -ForegroundColor White