-- ============================================================
-- Actualizar hashes de password a BCrypt compatible con jBCrypt
-- ============================================================
USE sistema_pos_tecno_web;
GO

-- admin
UPDATE users SET password = '$2a$10$HIicC16NgZQqR8K9ACFbP.HU3NUdd8NTkPlyo.gFiaHlkv5wFHmna' WHERE email = 'admin@prueba.com';

-- manager
UPDATE users SET password = '$2a$10$LXdV9yOd9ryfr4Yfn8N7Jelqlg48sr5mXnAStXwEU3XZtIAvTugvq' WHERE email = 'manager@prueba.com';

-- sales
UPDATE users SET password = '$2a$10$.5dlRwyh51R.Z0Dgh.iKFu8apmtPEmaTci.pC.x76oHEI9J5zDnPC' WHERE email = 'sales@prueba.com';

PRINT '==========================================';
PRINT 'Hashes actualizados correctamente';
PRINT 'admin@prueba.com / admin';
PRINT 'manager@prueba.com / manager';
PRINT 'sales@prueba.com / sales';
PRINT '==========================================';
GO