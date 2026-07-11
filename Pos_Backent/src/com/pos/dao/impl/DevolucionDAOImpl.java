package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.DevolucionDAO;
import com.pos.dto.DevolucionDTO;
import com.pos.dto.UsuarioDTO;
import com.pos.dto.VentaDTO;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DevolucionDAOImpl implements DevolucionDAO {

    private static final String SELECT_BASE =
        "SELECT d.id, d.venta_id, d.user_id, d.fecha, d.motivo, d.total_devuelto, d.created_at, d.updated_at, " +
        "v.fecha AS v_fecha, v.total AS v_total, v.estado AS v_estado, " +
        "u.name AS u_name, u.email AS u_email " +
        "FROM devoluciones d " +
        "INNER JOIN ventas v ON d.venta_id = v.id " +
        "LEFT JOIN users u ON d.user_id = u.id";

    @Override
    public Optional<DevolucionDTO> findById(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE d.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar devolucion", e);
        }
        return Optional.empty();
    }

    @Override
    public List<DevolucionDTO> findAll(int limit, int offset) {
        List<DevolucionDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " ORDER BY d.fecha DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY")) {
            ps.setInt(1, offset);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar devoluciones", e);
        }
        return lista;
    }

    @Override
    public List<DevolucionDTO> findByFechaRange(LocalDateTime desde, LocalDateTime hasta) {
        List<DevolucionDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE d.fecha BETWEEN ? AND ? ORDER BY d.fecha DESC")) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar devoluciones por rango", e);
        }
        return lista;
    }

    @Override
    public List<DevolucionDTO> findByVentaId(Integer ventaId) {
        List<DevolucionDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE d.venta_id = ? ORDER BY d.fecha DESC")) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar devoluciones de venta", e);
        }
        return lista;
    }

    @Override
    public Integer insert(DevolucionDTO d) {
        String sql = "INSERT INTO devoluciones (venta_id, user_id, fecha, motivo, total_devuelto, created_at, updated_at) VALUES (?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getVentaId());
            ps.setInt(2, d.getUserId());
            ps.setTimestamp(3, Timestamp.valueOf(d.getFecha()));
            ps.setString(4, d.getMotivo());
            ps.setBigDecimal(5, d.getTotalDevuelto());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar devolucion", e);
        }
        return null;
    }

    @Override
    public List<Object[]> productosMasDevueltos(LocalDateTime desde, LocalDateTime hasta, int limite) {
        List<Object[]> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "SELECT dd.producto_id, SUM(dd.cantidad) AS total_devuelto, SUM(dd.subtotal) AS total_monto " +
                 "FROM detalle_devoluciones dd INNER JOIN devoluciones d ON dd.devolucion_id = d.id " +
                 "WHERE d.fecha BETWEEN ? AND ? " +
                 "GROUP BY dd.producto_id ORDER BY total_devuelto DESC OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY")) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            ps.setInt(3, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new Object[]{rs.getInt("producto_id"), rs.getBigDecimal("total_devuelto"), rs.getBigDecimal("total_monto")});
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener productos mas devueltos", e);
        }
        return lista;
    }

    private DevolucionDTO mapear(ResultSet rs) throws SQLException {
        DevolucionDTO d = new DevolucionDTO();
        d.setId(rs.getInt("id"));
        d.setVentaId(rs.getInt("venta_id"));
        d.setUserId(rs.getInt("user_id"));
        Timestamp f = rs.getTimestamp("fecha");
        if (f != null) d.setFecha(f.toLocalDateTime());
        d.setMotivo(rs.getString("motivo"));
        d.setTotalDevuelto(rs.getBigDecimal("total_devuelto"));
        Timestamp c = rs.getTimestamp("created_at");
        Timestamp u = rs.getTimestamp("updated_at");
        if (c != null) d.setCreatedAt(c.toLocalDateTime());
        if (u != null) d.setUpdatedAt(u.toLocalDateTime());

        int vId = rs.getInt("venta_id");
        if (!rs.wasNull()) {
            VentaDTO v = new VentaDTO();
            v.setId(vId);
            Timestamp vf = rs.getTimestamp("v_fecha");
            if (vf != null) v.setFecha(vf.toLocalDateTime());
            v.setTotal(rs.getBigDecimal("v_total"));
            d.setVenta(v);
        }
        int uId = rs.getInt("user_id");
        if (!rs.wasNull()) {
            UsuarioDTO usr = new UsuarioDTO();
            usr.setId(uId);
            usr.setName(rs.getString("u_name"));
            usr.setEmail(rs.getString("u_email"));
            d.setUsuario(usr);
        }
        return d;
    }
}