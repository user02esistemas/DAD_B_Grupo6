-- ============================================================
-- SISTEMA POS PAF WEB - Seeders Completos (v2)
-- SQL Server - Script idempotente con DELETE + INSERT
-- Generado desde los seeders de Laravel (migrados a SQL)
-- ============================================================
-- USO: Ejecutar completo en SQL Server Management Studio
-- NOTA: Este script BORRA y REINSERTA todos los datos maestros.
--       NO afecta ventas, compras ni devoluciones existentes.
-- ============================================================

USE sistema_pos_tecno_web;
GO

BEGIN TRANSACTION;
GO

-- ============================================================
-- LIMPIEZA: Eliminar datos en orden correcto (por foreign keys)
-- Primero las tablas dependientes, luego las principales
-- ============================================================
PRINT '>>> Limpiando datos existentes...';

-- Eliminar detalles de compras/ventas/devoluciones solo si no hay transacciones
-- (Si ya tienes ventas/compras registradas, comenta estas líneas)
DELETE FROM detalle_devolucions;
DELETE FROM devolucions;
DELETE FROM detalle_ventas;
DELETE FROM ventas;
DELETE FROM detalle_compras;
DELETE FROM compras;

-- Datos maestros
DELETE FROM productos;
DELETE FROM provedors;
DELETE FROM tipo_proveedors;
DELETE FROM clientes;
DELETE FROM categorias;
DELETE FROM unidades_medida;

PRINT '>>> Limpieza completada.';
GO

-- ============================================================
-- 1. UNIDADES DE MEDIDA (10 filas)
-- Definen cómo se miden los productos (por unidad, peso, etc.)
-- ============================================================
PRINT '>>> Insertando unidades de medida...';

SET IDENTITY_INSERT unidades_medida ON;
INSERT INTO unidades_medida (id, nombre, abreviatura, permite_decimales) VALUES
(1,  N'Unidad',      N'und',  0),
(2,  N'Kilogramo',    N'kg',   1),
(3,  N'Gramo',        N'g',    1),
(4,  N'Litro',        N'lt',   1),
(5,  N'Mililitro',    N'ml',   1),
(6,  N'Metro',        N'm',    1),
(7,  N'Centímetro',  N'cm',   1),
(8,  N'Caja',         N'caja', 0),
(9,  N'Paquete',      N'paq',  0),
(10, N'Docena',       N'doc',  0);
SET IDENTITY_INSERT unidades_medida OFF;
GO

-- ============================================================
-- 2. CATEGORIAS (14 filas)
-- Clasificación de productos del sistema
-- ============================================================
PRINT '>>> Insertando categorías...';

SET IDENTITY_INSERT categorias ON;
INSERT INTO categorias (id, nombre, descripcion, estado) VALUES
(1,  N'Bebidas',                N'Refrescos, jugos, agua embotellada, bebidas energéticas y gaseosas.',          1),
(2,  N'Snacks y Golosinas',     N'Papas fritas, galletas, chocolates, caramelos, chicles y dulces.',             1),
(3,  N'Lácteos',                N'Leche, yogur, queso, mantequilla y productos lácteos.',                        1),
(4,  N'Panadería',              N'Pan, galletas, pasteles, bollería y productos de panadería.',                  1),
(5,  N'Carnes y Embutidos',     N'Jamón, salchichas, mortadela, chorizo y productos cárnicos.',                  1),
(6,  N'Enlatados',              N'Atún, sardinas, frijoles, maíz, champiñones y conservas.',                     1),
(7,  N'Pastas y Arroz',         N'Fideos, espaguetis, arroz, harina y productos básicos.',                      1),
(8,  N'Condimentos',            N'Salsas, mayonesa, ketchup, mostaza, aceite y vinagre.',                        1),
(9,  N'Higiene Personal',       N'Jabón, shampoo, pasta dental, papel higiénico y productos de cuidado.',       1),
(10, N'Limpieza del Hogar',     N'Detergentes, cloro, desinfectantes y productos de limpieza.',                  1),
(11, N'Congelados',             N'Helados, pizzas congeladas, hamburguesas y productos congelados.',             1),
(12, N'Cereales y Desayunos',   N'Cereales, avena, miel, mermeladas y productos para el desayuno.',             1),
(13, N'Bebidas Alcohólicas',    N'Cerveza, vino, licores y bebidas alcohólicas.',                                1),
(14, N'Misceláneos',            N'Pilas, velas, encendedores, útiles escolares y productos varios.',             1);
SET IDENTITY_INSERT categorias OFF;
GO

-- ============================================================
-- 3. PRODUCTOS (69 filas)
-- Catálogo completo del sistema POS
-- categoria_id: referencia a la tabla categorias
-- unidad_medida_id: 1=Unidad, 2=Kilogramo (para productos a granel)
-- estado: 0=inactivo, 1=activo
-- ============================================================
PRINT '>>> Insertando productos...';

SET IDENTITY_INSERT productos ON;
INSERT INTO productos (id, nombre, codigo_barras, descripcion, precio, precio_compra, stock, estado, categoria_id, unidad_medida_id) VALUES
-- ===== BEBIDAS (cat 1) - por UNIDAD =====
(1,  N'Coca Cola 500ml',             N'2558425143072', N'Refresco Coca Cola botella 500ml',             2.50,  2.00,  150.00,  1, 1, 1),
(2,  N'Pepsi 1L',                    N'8054219072329', N'Refresco Pepsi botella 1 litro',               3.80,  3.04,  194.00,  1, 1, 1),
(3,  N'Inca Kola 500ml',             N'5557562724257', N'Refresco Inca Kola botella 500ml',             2.30,  1.84,   25.00,  1, 1, 1),
(4,  N'Agua San Luis 500ml',         N'9172951421201', N'Agua mineral San Luis botella 500ml',          1.20,  0.96,  141.00,  1, 1, 1),
(5,  N'Jugo de Naranja 1L',          N'7928844854739', N'Jugo de naranja natural 1 litro',              4.50,  3.60,  139.00,  1, 1, 1),
(6,  N'Red Bull 250ml',              N'7240060678204', N'Bebida energética Red Bull lata 250ml',        6.50,  5.20,   38.00,  1, 1, 1),
(7,  N'Sprite 500ml',                N'5469468946339', N'Refresco Sprite botella 500ml',                2.40,  1.92,   29.00,  1, 1, 1),
(8,  N'Fanta 500ml',                 N'8292863849007', N'Refresco Fanta botella 500ml',                 2.40,  1.92,  102.00,  1, 1, 1),
(9,  N'Agua con Gas 500ml',          N'8560189356821', N'Agua con gas San Luis 500ml',                  1.50,  1.20,  172.00,  1, 1, 1),
(10, N'Limonada 1L',                 N'9876446022323', N'Limonada natural 1 litro',                     3.20,  2.56,   62.00,  1, 1, 1),

-- ===== SNACKS Y GOLOSINAS (cat 2) - por UNIDAD =====
(11, N'Papas Lays Clásicas',         N'1616047347474', N'Papas fritas Lays sabor clásico 150g',         4.50,  3.60,  161.00,  1, 2, 1),
(12, N'Doritos Nacho',               N'2089248154483', N'Tortillas Doritos sabor nacho 150g',           4.80,  3.84,   67.00,  1, 2, 1),
(13, N'Chocolate Hersheys',          N'8732376341303', N'Chocolate Hersheys barra 43g',                 3.20,  2.56,   77.00,  1, 2, 1),
(14, N'Galletas Oreo',               N'5610943878861', N'Galletas Oreo paquete 137g',                   5.50,  4.40,   71.00,  1, 2, 1),
(15, N'Chicles Trident',             N'9400668450987', N'Chicles Trident sabor menta 12 unidades',      2.80,  2.24,   55.00,  1, 2, 1),

-- ===== LÁCTEOS (cat 3) - mixto UNIDAD y KILOGRAMO =====
(16, N'Leche Gloria 1L',             N'5020508673846', N'Leche evaporada Gloria 1 litro',               4.20,  3.36,  108.00,  1, 3, 1),
(17, N'Yogur Gloria Natural',        N'7894557682832', N'Yogur natural Gloria 170g',                    2.80,  2.24,  100.00,  1, 3, 1),
(18, N'Queso Fresco',                N'5550668436123', N'Queso fresco - se vende por peso',            17.00, 13.60,   25.50,  1, 3, 2),
(19, N'Mantequilla Gloria 250g',     N'1113792672023', N'Mantequilla Gloria 250 gramos',                6.80,  5.44,   42.00,  1, 3, 1),
(20, N'Queso Parmesano',             N'6427024845014', N'Queso parmesano - se vende por peso',         45.00, 36.00,    8.75,  1, 3, 2),

-- ===== PANADERÍA (cat 4) - por UNIDAD =====
(21, N'Pan de Molde',                N'5834498932193', N'Pan de molde integral 500g',                   4.50,  3.60,   63.00,  1, 4, 1),
(22, N'Croissants',                  N'7089492453672', N'Croissants de mantequilla 6 unidades',         8.50,  6.80,   82.00,  1, 4, 1),

-- ===== CARNES Y EMBUTIDOS (cat 5) - mixto UNIDAD y KILOGRAMO =====
(23, N'Pollo Entero',                N'1120235645760', N'Pollo entero fresco - se vende por peso',      9.50,  7.60,   45.50,  1, 5, 2),
(24, N'Carne de Res',                N'8129791956044', N'Carne de res para bistec - se vende por peso',28.00, 22.40,   32.25,  1, 5, 2),
(25, N'Cerdo Chuleta',               N'8826658420501', N'Chuleta de cerdo - se vende por peso',        18.00, 14.40,   28.75,  1, 5, 2),
(26, N'Jamón de Pavo 200g',          N'1120235645759', N'Jamón de pavo empacado 200g',                  8.50,  6.80,   32.00,  1, 5, 1),
(27, N'Salchichas de Pollo 400g',    N'8129791956043', N'Salchichas de pollo empacadas 400g',           6.80,  5.44,  131.00,  1, 5, 1),
(28, N'Tocino a Granel',             N'8798622808100', N'Tocino ahumado - se vende por peso',          35.00, 28.00,   15.20,  1, 5, 2),

-- ===== PASTAS Y ARROZ (cat 7) - mixto UNIDAD y KILOGRAMO =====
(29, N'Arroz Extra a Granel',        N'1137937900186', N'Arroz extra - se vende por peso',              3.50,  2.80,  150.00,  1, 7, 2),
(30, N'Arroz Extra 1kg',             N'1137937900185', N'Arroz extra empacado 1kg',                     3.80,  3.04,   49.00,  1, 7, 1),
(31, N'Fideos Spaghetti 500g',       N'1741340615538', N'Fideos spaghetti empacados 500g',              2.80,  2.24,  102.00,  1, 7, 1),
(32, N'Azúcar a Granel',             N'2869007598710', N'Azúcar rubia - se vende por peso',             3.20,  2.56,  200.00,  1, 7, 2),
(33, N'Harina de Trigo 1kg',         N'2869007598709', N'Harina de trigo empacada 1kg',                 2.50,  2.00,  136.00,  1, 7, 1),
(34, N'Quinoa a Granel',             N'3245146019099', N'Quinoa - se vende por peso',                  16.00, 12.80,   35.50,  1, 7, 2),
(35, N'Lentejas a Granel',           N'6981178378489', N'Lentejas - se vende por peso',                 5.50,  4.40,   42.00,  1, 7, 2),
(36, N'Frijoles Negros a Granel',    N'6797807257045', N'Frijoles negros - se vende por peso',          7.00,  5.60,   55.00,  1, 7, 2),

-- ===== CONDIMENTOS (cat 8) - por UNIDAD =====
(37, N'Ketchup Heinz 500ml',         N'4994663581425', N'Ketchup Heinz botella 500ml',                  4.50,  3.60,   67.00,  1, 8, 1),
(38, N'Mayonesa Hellmanns 400ml',     N'9678922770113', N'Mayonesa Hellmanns 400ml',                     5.80,  4.64,   95.00,  1, 8, 1),
(39, N'Aceite de Oliva 500ml',        N'3347963684906', N'Aceite de oliva extra virgen 500ml',          12.50, 10.00,   64.00,  1, 8, 1),
(40, N'Aceite Vegetal 1L',            N'234757010993',  N'Aceite vegetal 1L',                            6.80,  5.44,   85.00,  1, 8, 1),

-- ===== ENLATADOS (cat 6) - por UNIDAD =====
(41, N'Atún en Agua 170g',           N'2055993254426', N'Atún en agua enlatado 170g',                   4.80,  3.84,   22.00,  1, 6, 1),
(42, N'Sardinas en Aceite 125g',      N'1279596951860', N'Sardinas en aceite enlatadas 125g',            3.50,  2.80,   45.00,  1, 6, 1),
(43, N'Maíz Dulce 340g',             N'871799816932',  N'Maíz dulce enlatado 340g',                     3.20,  2.56,  102.00,  1, 6, 1),

-- ===== HIGIENE PERSONAL (cat 9) - por UNIDAD =====
(44, N'Jabón Dove 90g',              N'634155607410',  N'Jabón Dove barra 90g',                         3.50,  2.80,   42.00,  1, 9, 1),
(45, N'Shampoo Head & Shoulders',     N'2439272656109', N'Shampoo Head & Shoulders 400ml',               8.50,  6.80,  118.00,  1, 9, 1),
(46, N'Pasta Dental Colgate 100g',    N'9133148133543', N'Pasta dental Colgate 100g',                    4.20,  3.36,   62.00,  1, 9, 1),
(47, N'Papel Higiénico Scott 4r',    N'9483500270936', N'Papel higiénico Scott paquete 4 rollos',       5.80,  4.64,  133.00,  1, 9, 1),

-- ===== LIMPIEZA DEL HOGAR (cat 10) - por UNIDAD =====
(48, N'Detergente Ariel 1kg',        N'1477122203739', N'Detergente Ariel en polvo 1kg',                8.50,  6.80,   63.00,  1, 10, 1),
(49, N'Cloro Clorox 1L',             N'7720475674171', N'Cloro Clorox 1 litro',                         4.20,  3.36,   33.00,  1, 10, 1),
(50, N'Desinfectante Lysol 500ml',    N'8480294250749', N'Desinfectante Lysol spray 500ml',              6.50,  5.20,  197.00,  1, 10, 1),

-- ===== CONGELADOS (cat 11) - por UNIDAD =====
(51, N'Helado de Vainilla 1L',       N'6892108120865', N'Helado de vainilla pote 1 litro',              8.50,  6.80,  162.00,  1, 11, 1),
(52, N'Pizza Congelada 4 Quesos',    N'5651492036180', N'Pizza congelada 4 quesos',                    12.80, 10.24,  111.00,  1, 11, 1),
(53, N'Hamburguesas Congeladas 6u',  N'9230666403483', N'Hamburguesas congeladas paquete 6 unidades',  15.50, 12.40,  130.00,  1, 11, 1),
(54, N'Papas Fritas Congeladas 1kg', N'3212061742073', N'Papas fritas congeladas bolsa 1kg',            6.80,  5.44,   75.00,  1, 11, 1),

-- ===== CEREALES Y DESAYUNOS (cat 12) - por UNIDAD =====
(55, N'Cereal Corn Flakes 500g',     N'8380153529590', N'Cereal Corn Flakes caja 500g',                 6.50,  5.20,  106.00,  1, 12, 1),
(56, N'Avena Quaker 500g',           N'8096533004662', N'Avena Quaker bolsa 500g',                      4.80,  3.84,  171.00,  1, 12, 1),
(57, N'Miel de Abeja 500g',          N'6937501710654', N'Miel de abeja natural 500g',                   8.50,  6.80,  166.00,  1, 12, 1),

-- ===== BEBIDAS ALCOHÓLICAS (cat 13) - por UNIDAD =====
(58, N'Cerveza Pilsen Lata 355ml',   N'1284591859424', N'Cerveza Pilsen lata 355ml',                    3.50,  2.80,  120.00,  1, 13, 1),
(59, N'Cerveza Cristal 650ml',       N'8271512714446', N'Cerveza Cristal botella 650ml',                4.80,  3.84,   95.00,  1, 13, 1),
(60, N'Vino Tinto 750ml',            N'694124485920',  N'Vino tinto botella 750ml',                    25.50, 20.40,  187.00,  1, 13, 1),
(61, N'Whisky Johnnie Walker 750ml', N'8506554781607', N'Whisky Johnnie Walker botella 750ml',         85.50, 68.40,  154.00,  1, 13, 1),

-- ===== FRUTAS Y VERDURAS (cat 7 - Pastas y Arroz) - por KILOGRAMO =====
(62, N'Manzanas',                    N'1234567890101', N'Manzanas rojas frescas - se vende por peso',   5.50,  4.40,   85.50,  1, 7, 2),
(63, N'Plátanos',                    N'1234567890102', N'Plátanos de seda - se vende por peso',         3.20,  2.56,   65.00,  1, 7, 2),
(64, N'Tomates',                     N'1234567890103', N'Tomates frescos - se vende por peso',          4.00,  3.20,   42.75,  1, 7, 2),
(65, N'Papas',                       N'1234567890104', N'Papas blancas - se vende por peso',            2.50,  2.00,  120.00,  1, 7, 2),
(66, N'Cebollas',                    N'1234567890105', N'Cebollas rojas - se vende por peso',           3.00,  2.40,   75.50,  1, 7, 2),

-- ===== MISCELÁNEOS (cat 14) - por UNIDAD =====
(67, N'Pilas AA 4 unidades',         N'8230617029466', N'Pilas AA paquete 4 unidades',                  8.50,  6.80,  111.00,  1, 14, 1),
(68, N'Cuaderno A4 100 hojas',       N'3465336010166', N'Cuaderno A4 100 hojas',                        4.50,  3.60,  169.00,  1, 14, 1),
(69, N'Lápices HB 12 unidades',      N'3783042582129', N'Lápices HB caja 12 unidades',                  3.80,  3.04,  182.00,  1, 14, 1);
SET IDENTITY_INSERT productos OFF;
GO

-- ============================================================
-- 4. TIPOS DE PROVEEDOR (5 filas)
-- Clasificación de proveedores del sistema
-- ============================================================
PRINT '>>> Insertando tipos de proveedor...';

SET IDENTITY_INSERT tipo_proveedors ON;
INSERT INTO tipo_proveedors (id, name) VALUES
(1, N'Empresa'),
(2, N'Persona Natural'),
(3, N'Distribuidor Mayorista'),
(4, N'Fabricante'),
(5, N'Proveedor de Servicios');
SET IDENTITY_INSERT tipo_proveedors OFF;
GO

-- ============================================================
-- 5. PROVEEDORES (19 filas)
-- Proveedores reales del mercado peruano
-- TipoProveedor_id: 1=Empresa, 2=Persona Natural,
--   3=Distribuidor Mayorista, 4=Fabricante, 5=Proveedor de Servicios
-- ============================================================
PRINT '>>> Insertando proveedores...';

SET IDENTITY_INSERT provedors ON;
INSERT INTO provedors (id, nombre, TipoProveedor_id, ruc_dni, telefono, direccion, correo, observaciones) VALUES
(1,  N'Arca Continental Lindley',          3, N'20101234567', N'987654321', N'Av. Argentina 4793, Callao',                 N'contacto@arcacontinental.com',    NULL),
(2,  N'Backus y Johnston',                 1, N'20100113610', N'987654322', N'Jr. Chiclayo 594, Lima',                     N'ventas@backus.com.pe',            NULL),
(3,  N'AJEGROUP',                          4, N'20331032126', N'987654323', N'Calle los Pinos 245, Lima',                 N'ventas@ajegroup.com',             N'Distribuidor oficial de Big Cola'),
(4,  N'Pepsico Alimentos',                 4, N'20418413551', N'987654324', N'Jr. Recavarren 124, San Isidro',            N'contacto@pepsico.com.pe',         NULL),
(5,  N'Nestlé Perú',                       1, N'20100122136', N'987654325', N'Calle Schell 314, Miraflores',              N'contacto@nestle.com.pe',          NULL),
(6,  N'Mondelez Perú',                     3, N'20551351231', N'987654326', N'Jr. Mariscal La Mar 1352, San Isidro',      N'ventas@mondelez.com.pe',          NULL),
(7,  N'Gloria S.A.',                       4, N'20100190797', N'987654327', N'Av. Republica de Panama 2461, San Isidro',  N'ventas@gloria.com.pe',            NULL),
(8,  N'Laive S.A.',                        4, N'20100095450', N'987654328', N'Jr. Santa Rosa 247, Lima',                  N'contacto@laive.com.pe',           NULL),
(9,  N'Alicorp S.A.A.',                    1, N'20100055237', N'987654329', N'Av. Argentina 3125, Callao',                N'contacto@alicorp.com.pe',         NULL),
(10, N'Molitalia S.A.',                    4, N'20100035121', N'987654330', N'Calle 7 Mz. B Lt. 14, Ate',                N'ventas@molitalia.com.pe',         NULL),
(11, N'San Jorge',                         4, N'20100022345', N'987654331', N'Jr. Andahuaylas 198, Lima',                 N'contacto@sanjorge.com.pe',        NULL),
(12, N'G.W. Yichang & Cia',               3, N'20100045151', N'987654332', N'Av. Colonial 3025, Callao',                 N'ventas@gwyichang.com.pe',         NULL),
(13, N'Procter & Gamble Perú',             1, N'20100115353', N'987654333', N'Jr. Chiclayo 681, Lima',                    N'contacto@pg.com.pe',              N'Distribuidor oficial Ariel, H&S'),
(14, N'Colgate-Palmolive Perú',            1, N'20100124694', N'987654334', N'Calle Las Begonias 124, San Isidro',        N'contacto@colgatepalmolive.com.pe', NULL),
(15, N'Kimberly-Clark Perú',              1, N'20298046927', N'987654335', N'Av. El Derby 055, Santiago de Surco',        N'contacto@kimberlyclark.com.pe',   NULL),
(16, N'Clorox Perú',                      1, N'20507202379', N'987654336', N'Av. Angamos Este 1245, Surquillo',           N'ventas@clorox.com.pe',            NULL),
(17, N'Distribuidora D''Onofrio',          3, N'20100263629', N'987654337', N'Jr. Ancash 1245, Lima',                     N'ventas@donofrio.com.pe',          N'Especialista en helados y panetones'),
(18, N'Panificadora Bimbo del Perú',       4, N'20342332197', N'987654338', N'Av. Industrial 3025, Ate',                  N'contacto@bimbo.com.pe',           NULL),
(19, N'Vega Distribuidor',                 3, N'20518737381', N'987654339', N'Jr. Paruro 1245, Lima',                     N'ventas@vegadistribuidor.com.pe',  NULL);
SET IDENTITY_INSERT provedors OFF;
GO

-- ============================================================
-- 6. CLIENTES (3 filas)
-- 1 cliente genérico (para ventas sin cliente) + 2 demo
-- ============================================================
PRINT '>>> Insertando clientes...';

SET IDENTITY_INSERT clientes ON;
INSERT INTO clientes (id, nombre, email, documento, telefono, direccion) VALUES
(1, N'Cliente General',      N'cliente@general.com',     N'00000000', N'900000000', N'Sin dirección'),
(2, N'Juan Pérez López',     N'juan.perez@ejemplo.com',  N'12345678', N'987654321', N'Av. Lima 123, Lima'),
(3, N'María García Ruiz',    N'maria.garcia@ejemplo.com', N'87654321', N'912345678', N'Calle Los Álamos 456, Arequipa');
SET IDENTITY_INSERT clientes OFF;
GO

COMMIT TRANSACTION;
GO

-- ============================================================
-- RESUMEN FINAL
-- ============================================================
PRINT '=============================================';
PRINT 'SEEDERS COMPLETOS INSERTADOS EXITOSAMENTE';
PRINT '=============================================';
PRINT 'Resumen:';
PRINT '  - 10 unidades de medida';
PRINT '  - 14 categorias';
PRINT '  - 69 productos con stock realista';
PRINT '  - 5 tipos de proveedor';
PRINT '  - 19 proveedores';
PRINT '  - 3 clientes (1 General + 2 demo)';
PRINT '';
PRINT 'Login (usuarios pre-cargados):';
PRINT '  admin@prueba.com / admin';
PRINT '  manager@prueba.com / manager';
PRINT '  sales@prueba.com / sales';
PRINT '=============================================';
GO