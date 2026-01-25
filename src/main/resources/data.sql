-- =====================================================
-- DATOS INICIALES - OCANA TURISTICA
-- =====================================================
-- Este script se ejecuta automaticamente al iniciar
-- Solo se ejecuta si las tablas estan vacias
-- =====================================================

-- =====================================================
-- CATEGORIAS
-- =====================================================
INSERT INTO categories (id, name, description, icon, color, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Museos', 'Museos y galerias de arte de la region', 'museum', '#4A90D9', 1, true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Museos');

INSERT INTO categories (id, name, description, icon, color, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Parques', 'Parques naturales y areas recreativas', 'park', '#27AE60', 2, true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Parques');

INSERT INTO categories (id, name, description, icon, color, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Iglesias', 'Templos, iglesias y sitios religiosos', 'church', '#8E44AD', 3, true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Iglesias');

INSERT INTO categories (id, name, description, icon, color, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Plazas', 'Plazas principales y lugares publicos', 'square', '#E67E22', 4, true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Plazas');

INSERT INTO categories (id, name, description, icon, color, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Monumentos', 'Monumentos historicos y estatuas', 'monument', '#E74C3C', 5, true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Monumentos');

INSERT INTO categories (id, name, description, icon, color, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Miradores', 'Miradores y puntos panoramicos', 'viewpoint', '#1ABC9C', 6, true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Miradores');

INSERT INTO categories (id, name, description, icon, color, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Arquitectura', 'Edificios historicos y arquitectura colonial', 'building', '#9B59B6', 7, true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Arquitectura');

INSERT INTO categories (id, name, description, icon, color, display_order, is_active, created_at, updated_at)
SELECT gen_random_uuid(), 'Naturaleza', 'Reservas naturales y ecoturismo', 'nature', '#2ECC71', 8, true, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Naturaleza');
