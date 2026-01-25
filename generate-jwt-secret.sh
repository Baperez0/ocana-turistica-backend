#!/bin/bash

# Script para generar un JWT secret seguro
# Uso: ./generate-jwt-secret.sh

echo "🔐 Generando JWT Secret seguro..."
echo ""

# Generar secret de 256 bits (32 bytes) en base64
JWT_SECRET=$(openssl rand -base64 32)

echo "✅ JWT Secret generado:"
echo "JWT_SECRET=$JWT_SECRET"
echo ""

# Crear archivo .env si no existe
if [ ! -f .env ]; then
    echo "📝 Creando archivo .env..."
    cp .env.example .env
    echo "✅ Archivo .env creado desde .env.example"
else
    echo "⚠️  El archivo .env ya existe"
fi

echo ""
echo "🔧 Para usar este secret:"
echo "1. Copia la línea JWT_SECRET de arriba"
echo "2. Pégala en tu archivo .env"
echo "3. Reemplaza la línea JWT_SECRET existente"
echo ""
echo "⚠️  IMPORTANTE: Nunca compartas este secret en repositorios públicos"
echo "🔒 Guárdalo de forma segura en tu sistema de gestión de secretos"