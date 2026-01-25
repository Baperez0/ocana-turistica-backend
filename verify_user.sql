-- Script para marcar usuario como verificado
-- Ejecutar en pgAdmin o psql

UPDATE users
SET
    is_verified = true,
    email_verified_at = CURRENT_TIMESTAMP,
    email_verification_token = NULL,
    email_verification_token_expiry = NULL
WHERE email = 'usuario@example.com';

-- Verificar el cambio
SELECT
    email,
    name,
    is_verified,
    email_verified_at
FROM users
WHERE email = 'usuario@example.com';
