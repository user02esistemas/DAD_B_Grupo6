package com.pos.web.config;

import java.util.HashMap;
import java.util.Map;

/**
 * Mapa URL → permiso requerido.
 * Define la asociacion entre rutas del sistema y permisos del sistema de Spatie.
 */
public final class PermisosMap {

    private static final Map<String, String> MAPA = new HashMap<>();

    static {
        // Categoria
        MAPA.put("/inventario/categorias", "categoria-listar");
        MAPA.put("/inventario/categorias/crear", "categoria-crear");
        MAPA.put("/inventario/categorias/editar", "categoria-editar");
        MAPA.put("/inventario/categorias/eliminar", "categoria-eliminar");
        // Producto
        MAPA.put("/inventario/productos", "producto-listar");
        MAPA.put("/inventario/productos/crear", "producto-crear");
        MAPA.put("/inventario/productos/editar", "producto-editar");
        MAPA.put("/inventario/productos/eliminar", "producto-eliminar");
        // Unidades de medida
        MAPA.put("/inventario/unidades-medida", "producto-listar");
        MAPA.put("/inventario/unidades-medida/crear", "producto-crear");
        MAPA.put("/inventario/unidades-medida/editar", "producto-editar");
        MAPA.put("/inventario/unidades-medida/eliminar", "producto-eliminar");
        // Proveedores
        MAPA.put("/proveedores", "proveedor-listar");
        MAPA.put("/proveedores/crear", "proveedor-crear");
        MAPA.put("/proveedores/editar", "proveedor-editar");
        MAPA.put("/proveedores/eliminar", "proveedor-eliminar");
        // Clientes
        MAPA.put("/clientes", "cliente-listar");
        MAPA.put("/clientes/crear", "cliente-crear");
        MAPA.put("/clientes/editar", "cliente-editar");
        MAPA.put("/clientes/eliminar", "cliente-eliminar");
        // Compras
        MAPA.put("/compras", "compra-listar");
        MAPA.put("/compras/crear", "compra-crear");
        MAPA.put("/compras/eliminar", "compra-eliminar");
        // Ventas
        MAPA.put("/ventas", "venta-listar");
        MAPA.put("/ventas/crear", "venta-crear");
        MAPA.put("/ventas/editar", "venta-editar");
        MAPA.put("/ventas/eliminar", "venta-eliminar");
        MAPA.put("/ventas/anular", "venta-anular");
        // Devoluciones
        MAPA.put("/devoluciones", "devolucion-listar");
        MAPA.put("/devoluciones/crear", "devolucion-crear");
        // Reportes
        MAPA.put("/reportes", "reporte-ver");
        MAPA.put("/reportes/exportar", "reporte-exportar");
        // Configuracion
        MAPA.put("/configuracion", "usuario-listar");
        MAPA.put("/configuracion/crear", "usuario-crear");
        MAPA.put("/configuracion/editar", "usuario-editar");
        MAPA.put("/configuracion/eliminar", "usuario-eliminar");
        // Dashboard
        MAPA.put("/dashboard", "reporte-ver");
    }

    private PermisosMap() {}

    public static String getPermisoRequerido(String url) {
        if (url == null) return null;
        // Normalizar: quitar contextPath ya viene sin el. Quitar trailing slash.
        String u = url;
        if (u.startsWith("/")) u = u.substring(1);
        if (u.endsWith("/")) u = u.substring(0, u.length() - 1);
        // Primero probar ruta completa
        String permiso = MAPA.get("/" + u);
        if (permiso != null) return permiso;
        // Buscar prefijo (mas largo a mas corto)
        String[] partes = u.split("/");
        StringBuilder sb = new StringBuilder("/");
        for (int i = 0; i < partes.length; i++) {
            if (i > 0) sb.append('/');
            sb.append(partes[i]);
            permiso = MAPA.get(sb.toString());
            if (permiso != null) return permiso;
        }
        return null;
    }
}