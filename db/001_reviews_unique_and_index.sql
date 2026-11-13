-- =====================================================
-- 001: unicidad y índice de reseñas (tabla reviews)
-- Se ejecuta A MANO en la base de datos (PostgreSQL) ANTES de desplegar.
-- Spring no lo aplica solo: con ddl-auto=update no se garantiza el nombre
-- de la constraint ni el índice.
--
-- 1) Antes de añadir la constraint, revisar duplicados. Si la consulta
--    devuelve filas, hay que borrar o fusionar esas reseñas primero;
--    si no, el ALTER TABLE falla.
-- =====================================================
SELECT user_id, reviewable_type, reviewable_id, COUNT(*)
FROM reviews
GROUP BY 1, 2, 3
HAVING COUNT(*) > 1;

-- 2) Constraint de unicidad (un usuario, una reseña por lugar).
ALTER TABLE reviews
    ADD CONSTRAINT uk_reviews_user_place UNIQUE (user_id, reviewable_type, reviewable_id);

-- 3) Índice para listar reseñas por lugar.
CREATE INDEX IF NOT EXISTS idx_reviews_place ON reviews (reviewable_type, reviewable_id);
