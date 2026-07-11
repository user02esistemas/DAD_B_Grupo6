-- ============================================================
-- SISTEMA POS PAF WEB - SQL SERVER
-- Base de datos: sistema_pos_tecno_web
-- Migrado desde Laravel/MySQL a SQL Server
-- ============================================================

USE master;
GO

IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'sistema_pos_tecno_web')
BEGIN
    CREATE DATABASE sistema_pos_tecno_web
    COLLATE Modern_Spanish_CI_AS;
END
GO

USE sistema_pos_tecno_web;
GO

-- Limpiar tablas si existen (orden inverso por dependencias)
IF OBJECT_ID('detalle_devoluciones', 'U') IS NOT NULL DROP TABLE detalle_devoluciones;
IF OBJECT_ID('devoluciones', 'U') IS NOT NULL DROP TABLE devoluciones;
IF OBJECT_ID('detalle_ventas', 'U') IS NOT NULL DROP TABLE detalle_ventas;
IF OBJECT_ID('ventas', 'U') IS NOT NULL DROP TABLE ventas;
IF OBJECT_ID('detalle_compras', 'U') IS NOT NULL DROP TABLE detalle_compras;
IF OBJECT_ID('compras', 'U') IS NOT NULL DROP TABLE compras;
IF OBJECT_ID('clientes', 'U') IS NOT NULL DROP TABLE clientes;
IF OBJECT_ID('productos', 'U') IS NOT NULL DROP TABLE productos;
IF OBJECT_ID('unidades_medida', 'U') IS NOT NULL DROP TABLE unidades_medida;
IF OBJECT_ID('categorias', 'U') IS NOT NULL DROP TABLE categorias;
IF OBJECT_ID('provedors', 'U') IS NOT NULL DROP TABLE provedors;
IF OBJECT_ID('tipo_proveedors', 'U') IS NOT NULL DROP TABLE tipo_proveedors;
IF OBJECT_ID('configuracions', 'U') IS NOT NULL DROP TABLE configuracions;
IF OBJECT_ID('role_has_permissions', 'U') IS NOT NULL DROP TABLE role_has_permissions;
IF OBJECT_ID('model_has_permissions', 'U') IS NOT NULL DROP TABLE model_has_permissions;
IF OBJECT_ID('model_has_roles', 'U') IS NOT NULL DROP TABLE model_has_roles;
IF OBJECT_ID('roles', 'U') IS NOT NULL DROP TABLE roles;
IF OBJECT_ID('permissions', 'U') IS NOT NULL DROP TABLE permissions;
IF OBJECT_ID('users', 'U') IS NOT NULL DROP TABLE users;
GO

-- ============================================================
-- 1. USUARIOS (empleados del sistema)
-- ============================================================
CREATE TABLE users (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(255) NOT NULL,
    email NVARCHAR(255) NOT NULL UNIQUE,
    password NVARCHAR(255) NOT NULL,
    documento NVARCHAR(20) NOT NULL,
    direccion NVARCHAR(255) NOT NULL,
    telefono NVARCHAR(20) NOT NULL,
    email_verified_at DATETIME2 NULL,
    remember_token NVARCHAR(100) NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================================
-- 2. SISTEMA DE PERMISOS (Spatie Permission - implementación manual)
-- ============================================================
CREATE TABLE permissions (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(125) NOT NULL,
    guard_name NVARCHAR(25) NOT NULL DEFAULT 'web',
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT UQ_permissions UNIQUE (name, guard_name)
);
GO

CREATE TABLE roles (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(125) NOT NULL,
    guard_name NVARCHAR(25) NOT NULL DEFAULT 'web',
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT UQ_roles UNIQUE (name, guard_name)
);
GO

CREATE TABLE model_has_permissions (
    permission_id INT NOT NULL,
    model_type NVARCHAR(255) NOT NULL,
    model_id BIGINT NOT NULL,
    PRIMARY KEY (permission_id, model_id, model_type),
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);
GO

CREATE TABLE model_has_roles (
    role_id INT NOT NULL,
    model_type NVARCHAR(255) NOT NULL,
    model_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, model_id, model_type),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);
GO

CREATE TABLE role_has_permissions (
    permission_id INT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (permission_id, role_id),
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);
GO

-- ============================================================
-- 3. CATEGORIAS
-- ============================================================
CREATE TABLE categorias (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nombre NVARCHAR(255) NOT NULL,
    descripcion NVARCHAR(MAX) NULL,
    estado BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================================
-- 4. UNIDADES DE MEDIDA
-- ============================================================
CREATE TABLE unidades_medida (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nombre NVARCHAR(50) NOT NULL,
    abreviatura NVARCHAR(10) NOT NULL,
    permite_decimales BIT NOT NULL DEFAULT 0,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT UQ_um_nombre UNIQUE (nombre),
    CONSTRAINT UQ_um_abrev UNIQUE (abreviatura)
);
GO

-- ============================================================
-- 5. PRODUCTOS
-- ============================================================
CREATE TABLE productos (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nombre NVARCHAR(255) NOT NULL,
    codigo_barras NVARCHAR(255) NULL,
    descripcion NVARCHAR(MAX) NULL,
    precio DECIMAL(10,2) NOT NULL,
    precio_compra DECIMAL(10,2) DEFAULT 0,
    stock DECIMAL(10,3) NOT NULL DEFAULT 0,
    estado BIT NOT NULL DEFAULT 1,
    categoria_id INT NOT NULL,
    unidad_medida_id INT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT UQ_productos_codigo UNIQUE (codigo_barras),
    FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE CASCADE,
    FOREIGN KEY (unidad_medida_id) REFERENCES unidades_medida(id) ON DELETE SET NULL
);
GO

-- ============================================================
-- 6. TIPO DE PROVEEDORES
-- ============================================================
CREATE TABLE tipo_proveedors (
    id SMALLINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(255) NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================================
-- 7. PROVEEDORES
-- ============================================================
CREATE TABLE provedors (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nombre NVARCHAR(255) NOT NULL,
    ruc_dni NVARCHAR(20) NOT NULL UNIQUE,
    telefono NVARCHAR(20) NULL,
    direccion NVARCHAR(255) NULL,
    correo NVARCHAR(255) NULL,
    observaciones NVARCHAR(MAX) NULL,
    TipoProveedor_id SMALLINT NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    FOREIGN KEY (TipoProveedor_id) REFERENCES tipo_proveedors(id) ON DELETE CASCADE
);
GO

-- ============================================================
-- 8. CLIENTES
-- ============================================================
CREATE TABLE clientes (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nombre NVARCHAR(255) NOT NULL,
    email NVARCHAR(255) NOT NULL,
    documento NVARCHAR(11) NOT NULL,
    telefono NVARCHAR(9) NOT NULL,
    direccion NVARCHAR(255) NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT UQ_clientes_email UNIQUE (email),
    CONSTRAINT UQ_clientes_documento UNIQUE (documento),
    CONSTRAINT UQ_clientes_telefono UNIQUE (telefono)
);
GO

-- ============================================================
-- 9. COMPRAS (cabecera)
-- ============================================================
CREATE TABLE compras (
    id INT IDENTITY(1,1) PRIMARY KEY,
    fecha DATETIME2 NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    estado NVARCHAR(20) NOT NULL DEFAULT 'activo',
    proveedor_id INT NOT NULL,
    user_id INT NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT CK_compras_estado CHECK (estado IN ('activo', 'anulado')),
    FOREIGN KEY (proveedor_id) REFERENCES provedors(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
GO

-- ============================================================
-- 10. DETALLE DE COMPRAS
-- ============================================================
CREATE TABLE detalle_compras (
    id INT IDENTITY(1,1) PRIMARY KEY,
    compra_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad DECIMAL(10,3) NOT NULL DEFAULT 1,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    FOREIGN KEY (compra_id) REFERENCES compras(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE
);
GO

-- ============================================================
-- 11. VENTAS (cabecera)
-- ============================================================
CREATE TABLE ventas (
    id INT IDENTITY(1,1) PRIMARY KEY,
    fecha DATETIME2 NOT NULL,
    metodo_pago NVARCHAR(50) NULL,
    total DECIMAL(10,2) NOT NULL,
    estado NVARCHAR(20) NOT NULL DEFAULT 'pendiente',
    user_id INT NOT NULL,
    cliente_id INT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    CONSTRAINT CK_ventas_estado CHECK (estado IN ('pendiente', 'completada', 'anulada')),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE SET NULL
);
GO

-- ============================================================
-- 12. DETALLE DE VENTAS
-- ============================================================
CREATE TABLE detalle_ventas (
    id INT IDENTITY(1,1) PRIMARY KEY,
    venta_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad DECIMAL(10,3) NOT NULL DEFAULT 1,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    FOREIGN KEY (venta_id) REFERENCES ventas(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE
);
GO

-- ============================================================
-- 13. DEVOLUCIONES
-- ============================================================
CREATE TABLE devoluciones (
    id INT IDENTITY(1,1) PRIMARY KEY,
    venta_id INT NOT NULL,
    user_id INT NOT NULL,
    fecha DATETIME2 NOT NULL,
    motivo NVARCHAR(MAX) NULL,
    total_devuelto DECIMAL(10,2) NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    FOREIGN KEY (venta_id) REFERENCES ventas(id) ON DELETE NO ACTION,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE NO ACTION
);
GO

-- ============================================================
-- 14. DETALLE DE DEVOLUCIONES
-- ============================================================
CREATE TABLE detalle_devoluciones (
    id INT IDENTITY(1,1) PRIMARY KEY,
    devolucion_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE(),
    FOREIGN KEY (devolucion_id) REFERENCES devoluciones(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE CASCADE
);
GO

-- ============================================================
-- 15. CONFIGURACION DEL SISTEMA
-- ============================================================
CREATE TABLE configuracions (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nombre_sistema NVARCHAR(255) NOT NULL,
    logo NVARCHAR(255) NULL,
    direccion NVARCHAR(255) NULL,
    telefono NVARCHAR(20) NULL,
    correo NVARCHAR(255) NULL,
    igv DECIMAL(4,2) NOT NULL DEFAULT 18.00,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2 DEFAULT GETDATE()
);
GO

-- ============================================================
-- INDICES ADICIONALES PARA PERFORMANCE
-- ============================================================
CREATE INDEX IX_productos_codigo ON productos(codigo_barras);
CREATE INDEX IX_productos_categoria ON productos(categoria_id);
CREATE INDEX IX_productos_estado ON productos(estado);
CREATE INDEX IX_ventas_fecha ON ventas(fecha);
CREATE INDEX IX_ventas_estado ON ventas(estado);
CREATE INDEX IX_ventas_cliente ON ventas(cliente_id);
CREATE INDEX IX_ventas_user ON ventas(user_id);
CREATE INDEX IX_compras_fecha ON compras(fecha);
CREATE INDEX IX_compras_proveedor ON compras(proveedor_id);
CREATE INDEX IX_compras_estado ON compras(estado);
CREATE INDEX IX_detalle_ventas_venta ON detalle_ventas(venta_id);
CREATE INDEX IX_detalle_ventas_producto ON detalle_ventas(producto_id);
CREATE INDEX IX_detalle_compras_compra ON detalle_compras(compra_id);
CREATE INDEX IX_detalle_compras_producto ON detalle_compras(producto_id);
CREATE INDEX IX_devoluciones_venta ON devoluciones(venta_id);
CREATE INDEX IX_devoluciones_fecha ON devoluciones(fecha);
GO

-- ============================================================
-- SEED: DATOS INICIALES
-- ============================================================

-- Unidades de medida
SET IDENTITY_INSERT unidades_medida ON;
INSERT INTO unidades_medida (id, nombre, abreviatura, permite_decimales) VALUES
(1, N'Unidad', N'und', 0),
(2, N'Kilogramo', N'kg', 1),
(3, N'Gramo', N'g', 1),
(4, N'Litro', N'lt', 1),
(5, N'Mililitro', N'ml', 1),
(6, N'Metro', N'm', 1),
(7, N'Centimetro', N'cm', 1),
(8, N'Caja', N'caja', 0),
(9, N'Paquete', N'paq', 0),
(10, N'Docena', N'doc', 0);
SET IDENTITY_INSERT unidades_medida OFF;
GO

-- Tipos de proveedores
SET IDENTITY_INSERT tipo_proveedors ON;
INSERT INTO tipo_proveedors (id, name) VALUES
(1, N'Mayorista'),
(2, N'Minorista'),
(3, N'Distribuidor'),
(4, N'Fabricante');
SET IDENTITY_INSERT tipo_proveedors OFF;
GO

-- Categorias de ejemplo
SET IDENTITY_INSERT categorias ON;
INSERT INTO categorias (id, nombre, descripcion, estado) VALUES
(1, N'Abarrotes', N'Productos de primera necesidad', 1),
(2, N'Bebidas', N'Bebidas gaseosas, jugos, agua', 1),
(3, N'Lacteos', N'Leche, yogurt, queso', 1),
(4, N'Panaderia', N'Pan, pasteles, galletas', 1),
(5, N'Limpieza', N'Productos de limpieza del hogar', 1),
(6, N'Snacks', N'Galletas, caramelos, chocolates', 1);
SET IDENTITY_INSERT categorias OFF;
GO

-- Usuarios iniciales (BCrypt hashes generados)
-- admin -> $2b$10$bbOqqcryuIJHFRHbeFg/9ewyH4eYTACQ8ZjmuREj6NUHOQQpLp5VO
-- manager -> $2b$10$rTczeFTaJAsmlMLKM.VRdOLs6vCC7BXdhrqbRy5CMyq.30ATGSrpO
-- sales -> $2b$10$NZZJyrMy7N3Xqv4.VydiF.m1RDpSncbMknjbdffWAK6hKtgiGJVdq
SET IDENTITY_INSERT users ON;
INSERT INTO users (id, name, email, password, documento, direccion, telefono) VALUES
(1, N'Usuario Administrador', N'admin@prueba.com',
  N'$2b$10$bbOqqcryuIJHFRHbeFg/9ewyH4eYTACQ8ZjmuREj6NUHOQQpLp5VO',
  N'74400272', N'Av. Principal 123', N'912301375'),
(2, N'Usuario Manager', N'manager@prueba.com',
  N'$2b$10$rTczeFTaJAsmlMLKM.VRdOLs6vCC7BXdhrqbRy5CMyq.30ATGSrpO',
  N'74400273', N'Av. Secundaria 456', N'912301376'),
(3, N'Usuario Vendedor', N'sales@prueba.com',
  N'$2b$10$NZZJyrMy7N3Xqv4.VydiF.m1RDpSncbMknjbdffWAK6hKtgiGJVdq',
  N'74400274', N'Av. Terciaria 789', N'912301377');
SET IDENTITY_INSERT users OFF;
GO

-- Roles
SET IDENTITY_INSERT roles ON;
INSERT INTO roles (id, name, guard_name) VALUES
(1, N'Administrador', N'web'),
(2, N'Manager', N'web'),
(3, N'Vendedor', N'web');
SET IDENTITY_INSERT roles OFF;
GO

-- Asignar roles a usuarios
INSERT INTO model_has_roles (role_id, model_type, model_id) VALUES
(1, N'App\Models\User', 1),
(2, N'App\Models\User', 2),
(3, N'App\Models\User', 3);
GO

-- Permisos
INSERT INTO permissions (name, guard_name) VALUES
-- Roles y usuarios
(N'rol-listar', N'web'), (N'rol-crear', N'web'), (N'rol-editar', N'web'), (N'rol-eliminar', N'web'),
(N'usuario-listar', N'web'), (N'usuario-crear', N'web'), (N'usuario-editar', N'web'),
(N'usuario-eliminar', N'web'), (N'usuario-activar', N'web'),
-- Categorias
(N'categoria-listar', N'web'), (N'categoria-crear', N'web'), (N'categoria-editar', N'web'),
(N'categoria-eliminar', N'web'), (N'categoria-activar', N'web'),
-- Productos
(N'producto-listar', N'web'), (N'producto-crear', N'web'), (N'producto-editar', N'web'),
(N'producto-eliminar', N'web'), (N'producto-activar', N'web'),
-- Ventas
(N'venta-listar', N'web'), (N'venta-crear', N'web'), (N'venta-editar', N'web'),
(N'venta-eliminar', N'web'), (N'venta-anular', N'web'), (N'venta-activar', N'web'), (N'venta-ver', N'web'),
-- Compras
(N'compra-listar', N'web'), (N'compra-crear', N'web'), (N'compra-eliminar', N'web'),
(N'compra-anular', N'web'), (N'compra-ver', N'web'),
-- Clientes
(N'cliente-listar', N'web'), (N'cliente-crear', N'web'), (N'cliente-editar', N'web'),
(N'cliente-eliminar', N'web'), (N'cliente-ver', N'web'),
-- Proveedores
(N'proveedor-listar', N'web'), (N'proveedor-crear', N'web'), (N'proveedor-editar', N'web'),
(N'proveedor-eliminar', N'web'), (N'proveedor-ver', N'web'),
-- Devoluciones
(N'devolucion-listar', N'web'), (N'devolucion-crear', N'web'), (N'devolucion-ver', N'web'),
-- Reportes
(N'reporte-generar', N'web'), (N'reporte-exportar', N'web'), (N'reporte-ver', N'web'),
-- Otros
(N'comprobante-venta', N'web');
GO

-- Todos los permisos al Administrador
INSERT INTO role_has_permissions (role_id, permission_id)
SELECT 1, id FROM permissions;
GO

-- Permisos para Manager (todos excepto roles)
INSERT INTO role_has_permissions (role_id, permission_id)
SELECT 2, id FROM permissions WHERE name NOT LIKE 'rol-%';
GO

-- Permisos para Vendedor
INSERT INTO role_has_permissions (role_id, permission_id)
SELECT 3, id FROM permissions WHERE name IN (
    N'venta-listar', N'venta-crear', N'venta-anular', N'venta-activar', N'venta-ver',
    N'devolucion-listar', N'devolucion-crear', N'devolucion-ver',
    N'cliente-listar', N'cliente-crear', N'cliente-editar', N'cliente-ver',
    N'producto-listar', N'categoria-listar',
    N'reporte-generar', N'reporte-ver',
    N'comprobante-venta'
);
GO

-- Configuracion inicial del sistema
INSERT INTO configuracions (nombre_sistema, direccion, telefono, correo, igv) VALUES
(N'Sistema POS PAF Web', N'Av. Principal 123', N'912301375', N'admin@prueba.com', 18.00);
GO

-- Productos de ejemplo
SET IDENTITY_INSERT productos ON;
INSERT INTO productos (id, nombre, codigo_barras, descripcion, precio, precio_compra, stock, estado, categoria_id, unidad_medida_id) VALUES
(1, N'Arroz Costeno 1kg', N'7750105000010', N'Arroz superior paquete 1kg', 5.50, 4.20, 100.000, 1, 1, 2),
(2, N'Azucar Rubia 1kg', N'7750105000027', N'Azucar rubia paquete 1kg', 4.80, 3.50, 80.000, 1, 1, 2),
(3, N'Coca-Cola 500ml', N'7750105000034', N'Gaseosa Coca-Cola botella 500ml', 3.50, 2.50, 50.000, 1, 2, 1),
(4, N'Leche Gloria 1L', N'7750105000041', N'Leche evaporada entera 1L', 4.20, 3.20, 40.000, 1, 3, 1),
(5, N'Pan Frances', NULL, N'Pan frances unidad', 0.30, 0.20, 200.000, 1, 4, 1);
SET IDENTITY_INSERT productos OFF;
GO

-- Proveedores de ejemplo
SET IDENTITY_INSERT provedors ON;
INSERT INTO provedors (id, nombre, ruc_dni, telefono, direccion, correo, observaciones, TipoProveedor_id) VALUES
(1, N'Distribuidora ABC S.A.C.', N'20123456789', N'987654321', N'Av. Industrial 123', N'ventas@abc.com', N'Distribuidor principal', 3),
(2, N'Comercial XYZ E.I.R.L.', N'20987654321', N'987123456', N'Jr. Comercial 456', N'info@xyz.com', NULL, 1);
SET IDENTITY_INSERT provedors OFF;
GO

-- Clientes de ejemplo
SET IDENTITY_INSERT clientes ON;
INSERT INTO clientes (id, nombre, email, documento, telefono, direccion) VALUES
(1, N'Cliente General', N'general@cliente.com', N'00000000', N'900000000', N'Sin direccion'),
(2, N'Juan Perez', N'juan.perez@email.com', N'12345678', N'987654321', N'Av. Lima 123'),
(3, N'Maria Lopez', N'maria.lopez@email.com', N'87654321', N'912345678', N'Jr. Cusco 456');
SET IDENTITY_INSERT clientes OFF;
GO

PRINT '============================================================';
PRINT 'BASE DE DATOS sistema_pos_tecno_web CREADA EXITOSAMENTE';
PRINT '============================================================';
PRINT 'Usuarios de prueba:';
PRINT '  admin@prueba.com / admin (Administrador)';
PRINT '  manager@prueba.com / manager (Manager)';
PRINT '  sales@prueba.com / sales (Vendedor)';
PRINT '============================================================';
GO