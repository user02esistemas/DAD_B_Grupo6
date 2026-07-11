package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.DetalleCompraDAO;
import com.pos.dto.DetalleCompraDTO;
import com.pos.dto.ProductoDTO;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DetalleCompraDAOImpl implements DetalleCompraDAO {

    private static final String SELECT_BASE =
        "SELECT dc.id, dc.compra_id, dc.producto_id, dc.cantidad, dc.precio_unitario, dc.subtotal, dc.created_at, dc.updated_at, " +
        "p.nombre AS p_nombre, p.codigo_barras AS p_cod, p.precio AS p_pre, p.precio_compra AS p_pc, p.stock AS p_st " +
        "FROM detalle_compras dc LEFT JOIN productos p ON dc.producto_id = p.id";

    @Override
    public List<DetalleCompraDTO> findByCompraId(Integer compraId) {
        List<DetalleCompraDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE dc.compra_id = ? ORDER BY dc.id")) {
            ps.setInt(1, compraId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar detalles de compra", e);
        }
        return lista;
    }

    @Override
    public Integer insert(DetalleCompraDTO d) {
        String sql = "INSERT INTO detalle_compras (compra_id, producto_id, cantidad, precio_unitario, subtotal, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getCompraId());
            ps.setInt(2, d.getProductoId());
            ps.setBigDecimal(3, d.getCantidad());
            ps.setBigDecimal(4, d.getPrecioUnitario());
            ps.setBigDecimal(5, d.getSubtotal());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar detalle de compra", e);
        }
        return null;
    }

    @Override
    public boolean deleteByCompraId(Integer compraId) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM detalle_compras WHERE compra_id = ?")) {
            ps.setInt(1, compraId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar detalles de compra", e);
        }
    }

    @Override
    public List<Object[]> productosMasComprados(LocalDateTime desde, LocalDateTime hasta, int limite) {
        List<Object[]> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "SELECT dc.producto_id, SUM(dc.cantidad) AS total_comprado " +
                 "FROM detalle_compras dc INNER JOIN compras c ON dc.compra_id = c.id " +
                 "WHERE c.fecha BETWEEN ? AND ? AND (c.estado IS NULL OR c.estado <> 'anulado') " +
                 "GROUP BY dc.producto_id ORDER BY total_comprado DESC OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY")) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            ps.setInt(3, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new Object[]{rs.getInt("producto_id"), rs.getBigDecimal("total_comprado")});
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener productos mas comprados", e);
        }
        return lista;
    }

    private DetalleCompraDTO mapear(ResultSet rs) throws SQLException {
        DetalleCompraDTO d = new DetalleCompraDTO();
        d.setId(rs.getInt("id"));
        d.setCompraId(rs.getInt("compra_id"));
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
            p.setPrecio(rs.getBigDecimal("p_pre"));
            p.setPrecioCompra(rs.getBigDecimal("p_pc"));
            p.setStock(rs.getBigDecimal("p_st"));
            d.setProducto(p);
        }
        return d;
    }
}