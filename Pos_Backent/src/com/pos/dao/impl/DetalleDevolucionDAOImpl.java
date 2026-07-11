package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.DetalleDevolucionDAO;
import com.pos.dto.DetalleDevolucionDTO;
import com.pos.dto.ProductoDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleDevolucionDAOImpl implements DetalleDevolucionDAO {

    private static final String SELECT_BASE =
        "SELECT dd.id, dd.devolucion_id, dd.producto_id, dd.cantidad, dd.precio_unitario, dd.subtotal, dd.created_at, dd.updated_at, " +
        "p.nombre AS p_nombre, p.codigo_barras AS p_cod, p.precio AS p_pre " +
        "FROM detalle_devoluciones dd LEFT JOIN productos p ON dd.producto_id = p.id";

    @Override
    public List<DetalleDevolucionDTO> findByDevolucionId(Integer devolucionId) {
        List<DetalleDevolucionDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE dd.devolucion_id = ? ORDER BY dd.id")) {
            ps.setInt(1, devolucionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar detalles de devolucion", e);
        }
        return lista;
    }

    @Override
    public Integer insert(DetalleDevolucionDTO d) {
        String sql = "INSERT INTO detalle_devoluciones (devolucion_id, producto_id, cantidad, precio_unitario, subtotal, created_at, updated_at) VALUES (?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getDevolucionId());
            ps.setInt(2, d.getProductoId());
            ps.setInt(3, d.getCantidad());
            ps.setBigDecimal(4, d.getPrecioUnitario());
            ps.setBigDecimal(5, d.getSubtotal());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar detalle de devolucion", e);
        }
        return null;
    }

    private DetalleDevolucionDTO mapear(ResultSet rs) throws SQLException {
        DetalleDevolucionDTO d = new DetalleDevolucionDTO();
        d.setId(rs.getInt("id"));
        d.setDevolucionId(rs.getInt("devolucion_id"));
        d.setProductoId(rs.getInt("producto_id"));
        d.setCantidad(rs.getInt("cantidad"));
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
            d.setProducto(p);
        }
        return d;
    }
}