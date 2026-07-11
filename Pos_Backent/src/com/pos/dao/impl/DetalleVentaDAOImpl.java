package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.DetalleVentaDAO;
import com.pos.dto.DetalleVentaDTO;
import com.pos.dto.ProductoDTO;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DetalleVentaDAOImpl implements DetalleVentaDAO {

    private static final String SELECT_BASE =
        "SELECT dv.id, dv.venta_id, dv.producto_id, dv.cantidad, dv.precio_unitario, dv.subtotal, dv.created_at, dv.updated_at, " +
        "p.nombre AS p_nombre, p.codigo_barras AS p_cod, p.descripcion AS p_desc, p.precio AS p_pre, p.precio_compra AS p_pc, p.stock AS p_st " +
        "FROM detalle_ventas dv LEFT JOIN productos p ON dv.producto_id = p.id";

    @Override
    public List<DetalleVentaDTO> findByVentaId(Integer ventaId) {
        List<DetalleVentaDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE dv.venta_id = ? ORDER BY dv.id")) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar detalles de venta", e);
        }
        return lista;
    }

    @Override
    public DetalleVentaDTO findByVentaYProducto(Integer ventaId, Integer productoId) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE dv.venta_id = ? AND dv.producto_id = ?")) {
            ps.setInt(1, ventaId);
            ps.setInt(2, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar detalle de venta", e);
        }
        return null;
    }

    @Override
    public Integer insert(DetalleVentaDTO d) {
        String sql = "INSERT INTO detalle_ventas (venta_id, producto_id, cantidad, precio_unitario, subtotal, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getVentaId());
            ps.setInt(2, d.getProductoId());
            ps.setBigDecimal(3, d.getCantidad());
            ps.setBigDecimal(4, d.getPrecioUnitario());
            ps.setBigDecimal(5, d.getSubtotal());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar detalle de venta", e);
        }
        return null;
    }

    @Override
    public boolean deleteByVentaId(Integer ventaId) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM detalle_ventas WHERE venta_id = ?")) {
            ps.setInt(1, ventaId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar detalles de venta", e);
        }
    }

    @Override
    public BigDecimal cantidadDevuelta(Integer ventaId, Integer productoId) {
        String sql = "SELECT ISNULL(SUM(dd.cantidad), 0) FROM detalle_devoluciones dd " +
                     "INNER JOIN devoluciones d ON dd.devolucion_id = d.id " +
                     "WHERE d.venta_id = ? AND dd.producto_id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            ps.setInt(2, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al calcular cantidad devuelta", e);
        }
        return BigDecimal.ZERO;
    }

    @Override
    public List<Object[]> productosMasVendidos(LocalDateTime desde, LocalDateTime hasta, int limite) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT dv.producto_id, SUM(dv.cantidad) AS total_vendido, SUM(dv.cantidad * dv.precio_unitario) AS total_ingresos " +
                     "FROM detalle_ventas dv INNER JOIN ventas v ON dv.venta_id = v.id " +
                     "WHERE v.fecha BETWEEN ? AND ? AND v.estado = 'completada' " +
                     "GROUP BY dv.producto_id ORDER BY total_vendido DESC OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            ps.setInt(3, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{
                        rs.getInt("producto_id"),
                        rs.getBigDecimal("total_vendido"),
                        rs.getBigDecimal("total_ingresos")
                    });
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener productos mas vendidos", e);
        }
        return lista;
    }

    @Override
    public List<Object[]> ventasPorProducto(LocalDateTime desde, LocalDateTime hasta) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT dv.producto_id, SUM(dv.cantidad) AS cantidad_vendida, SUM(dv.cantidad * dv.precio_unitario) AS ingresos " +
                     "FROM detalle_ventas dv INNER JOIN ventas v ON dv.venta_id = v.id " +
                     "WHERE v.fecha BETWEEN ? AND ? AND v.estado = 'completada' " +
                     "GROUP BY dv.producto_id";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{
                        rs.getInt("producto_id"),
                        rs.getBigDecimal("cantidad_vendida"),
                        rs.getBigDecimal("ingresos")
                    });
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener ventas por producto", e);
        }
        return lista;
    }

    private DetalleVentaDTO mapear(ResultSet rs) throws SQLException {
        DetalleVentaDTO d = new DetalleVentaDTO();
        d.setId(rs.getInt("id"));
        d.setVentaId(rs.getInt("venta_id"));
        d.setProductoId(rs.getInt("producto_id"));
        d.setCantidad(rs.getBigDecimal("cantidad"));
        d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
        d.setSubtotal(rs.getBigDecimal("subtotal"));
        Timestamp c = rs.getTimestamp("created_at");
        Timestamp u = rs.getTimestamp("updated_at");
        if (c != null) d.setCreatedAt(c.toLocalDateTime());
        if (u != null) d.setUpdatedAt(u.toLocalDateTime());
        int pId = rs.getInt("producto_id");
        if (!rs.wasNull()) {
            ProductoDTO p = new ProductoDTO();
            p.setId(pId);
            p.setNombre(rs.getString("p_nombre"));
            p.setCodigoBarras(rs.getString("p_cod"));
            p.setDescripcion(rs.getString("p_desc"));
            p.setPrecio(rs.getBigDecimal("p_pre"));
            p.setPrecioCompra(rs.getBigDecimal("p_pc"));
            p.setStock(rs.getBigDecimal("p_st"));
            d.setProducto(p);
        }
        return d;
    }
}