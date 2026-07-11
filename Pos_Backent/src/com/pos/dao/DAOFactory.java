package com.pos.dao;

import com.pos.dao.impl.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Factory singleton para los DAOs.
 */
public class DAOFactory {

    private static final Map<Class<?>, Object> INSTANCES = new HashMap<>();

    private DAOFactory() {
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(Class<T> type) {
        return (T) INSTANCES.computeIfAbsent(type, k -> {
            if (k == UsuarioDAO.class) return new UsuarioDAOImpl();
            if (k == CategoriaDAO.class) return new CategoriaDAOImpl();
            if (k == ProductoDAO.class) return new ProductoDAOImpl();
            if (k == UnidadMedidaDAO.class) return new UnidadMedidaDAOImpl();
            if (k == TipoProveedorDAO.class) return new TipoProveedorDAOImpl();
            if (k == ProveedorDAO.class) return new ProveedorDAOImpl();
            if (k == ClienteDAO.class) return new ClienteDAOImpl();
            if (k == VentaDAO.class) return new VentaDAOImpl();
            if (k == DetalleVentaDAO.class) return new DetalleVentaDAOImpl();
            if (k == CompraDAO.class) return new CompraDAOImpl();
            if (k == DetalleCompraDAO.class) return new DetalleCompraDAOImpl();
            if (k == DevolucionDAO.class) return new DevolucionDAOImpl();
            if (k == DetalleDevolucionDAO.class) return new DetalleDevolucionDAOImpl();
            if (k == ConfiguracionDAO.class) return new ConfiguracionDAOImpl();
            if (k == RolDAO.class) return new RolDAOImpl();
            if (k == PermisoDAO.class) return new PermisoDAOImpl();
            throw new IllegalArgumentException("DAO no registrado: " + k.getName());
        });
    }
}