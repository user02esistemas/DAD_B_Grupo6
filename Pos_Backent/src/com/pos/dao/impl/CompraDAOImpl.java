package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.CompraDAO;
import com.pos.dto.CompraDTO;
import com.pos.dto.ProveedorDTO;
import com.pos.dto.UsuarioDTO;
import com.pos.enums.EstadoCompra;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CompraDAOImpl implements CompraDAO {

    private static final String SELECT_BASE =
        "SELECT c.id, c.proveedor_id, c.user_id, c.fecha, c.total, c.estado, c.created_at, c.updated_at, " +
        "p.nombre AS p_nombre, p.ruc_dni AS p_ruc, p.telefono AS p_tel, p.direccion AS p_dir, p.correo AS p_correo, " +
        "u.name AS u_name, u.email AS u_email " +
        "FROM compras c " +
        "LEFT JOIN provedors p ON c.proveedor_id = p.id " +
        "LEFT JOIN users u ON c.user_id = u.id";

    @Override
    public Optional<CompraDTO> findById(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE c.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar compra", e);
        }
        return Optional.empty();
    }

    @Override
    public List<CompraDTO> findAll(Integer proveedorId, String estado, LocalDateTime fechaDesde, LocalDateTime fechaHasta, int limit, int offset) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (proveedorId != null) {
            sql.append(" AND c.proveedor_id = ? ");
            params.add(proveedorId);
        }
        if (estado != null && !estado.isBlank()) {
            sql.append(" AND c.estado = ? ");
            params.add(estado);
        }
        if (fechaDesde != null) {
            sql.append(" AND CAST(c.fecha AS DATE) >= CAST(? AS DATE) ");
            params.add(Timestamp.valueOf(fechaDesde));
        }
        if (fechaHasta != null) {
            sql.append(" AND CAST(c.fecha AS DATE) <= CAST(? AS DATE) ");
            params.add(Timestamp.valueOf(fechaHasta));
        }
        sql.append(" ORDER BY c.created_at DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        List<CompraDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            ps.setInt(i++, offset);
            ps.setInt(i, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar compras", e);
        }
        return lista;
    }

    @Override
    public int countAll(Integer proveedorId, String estado, LocalDateTime fechaDesde, LocalDateTime fechaHasta) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM compras WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (proveedorId != null) { sql.append(" AND proveedor_id = ? "); params.add(proveedorId); }
        if (estado != null && !estado.isBlank()) { sql.append(" AND estado = ? "); params.add(estado); }
        if (fechaDesde != null) { sql.append(" AND CAST(fecha AS DATE) >= CAST(? AS DATE) "); params.add(Timestamp.valueOf(fechaDesde)); }
        if (fechaHasta != null) { sql.append(" AND CAST(fecha AS DATE) <= CAST(? AS DATE) "); params.add(Timestamp.valueOf(fechaHasta)); }
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar compras", e);
        }
        return 0;
    }

    @Override
    public List<CompraDTO> findByFechaRange(LocalDateTime desde, LocalDateTime hasta) {
        List<CompraDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE c.fecha BETWEEN ? AND ? ORDER BY c.fecha DESC")) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar compras por rango", e);
        }
        return lista;
    }

    @Override
    public Integer insert(CompraDTO c) {
        String sql = "INSERT INTO compras (proveedor_id, user_id, fecha, total, estado, created_at, updated_at) VALUES (?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getProveedorId());
            ps.setInt(2, c.getUserId());
            ps.setTimestamp(3, Timestamp.valueOf(c.getFecha()));
            ps.setBigDecimal(4, c.getTotal());
            ps.setString(5, c.getEstado() == null ? EstadoCompra.ACTIVO.getValor() : c.getEstado().getValor());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar compra", e);
        }
        return null;
    }

    @Override
    public boolean updateEstado(Integer id, String estado) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE compras SET estado = ?, updated_at = GETDATE() WHERE id = ?")) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al cambiar estado de compra", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM compras WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar compra", e);
        }
    }

    @Override
    public BigDecimal totalCompras(LocalDateTime desde, LocalDateTime hasta) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "SELECT ISNULL(SUM(total), 0) FROM compras WHERE (estado IS NULL OR estado <> 'anulado') AND fecha BETWEEN ? AND ?")) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getBigDecimal(1); }
        } catch (SQLException e) {
            throw new RuntimeException("Error al calcular total compras", e);
        }
        return BigDecimal.ZERO;
    }

    @Override
    public List<Object[]> comprasPorProveedor(LocalDateTime desde, LocalDateTime hasta) {
        List<Object[]> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "SELECT p.nombre, SUM(c.total) AS total, COUNT(*) AS cantidad FROM compras c " +
                 "INNER JOIN provedors p ON c.proveedor_id = p.id " +
                 "WHERE c.fecha BETWEEN ? AND ? AND (c.estado IS NULL OR c.estado <> 'anulado') " +
                 "GROUP BY p.nombre ORDER BY total DESC")) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new Object[]{rs.getString("nombre"), rs.getBigDecimal("total"), rs.getInt("cantidad")});
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al agrupar compras por proveedor", e);
        }
        return lista;
    }

    @Override
    public List<Object[]> comprasPorDia(LocalDateTime desde, LocalDateTime hasta) {
        List<Object[]> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "SELECT CAST(fecha AS DATE) AS dia, SUM(total) AS total FROM compras " +
                 "WHERE fecha BETWEEN ? AND ? AND (estado IS NULL OR estado <> 'anulado') " +
                 "GROUP BY CAST(fecha AS DATE) ORDER BY dia")) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new Object[]{rs.getDate("dia"), rs.getBigDecimal("total")});
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al agrupar compras por dia", e);
        }
        return lista;
    }

    private CompraDTO mapear(ResultSet rs) throws SQLException {
        CompraDTO c = new CompraDTO();
        c.setId(rs.getInt("id"));
        c.setProveedorId(rs.getInt("proveedor_id"));
        c.setUserId(rs.getInt("user_id"));
        Timestamp f = rs.getTimestamp("fecha");
        if (f != null) c.setFecha(f.toLocalDateTime());
        c.setTotal(rs.getBigDecimal("total"));
        String estado = rs.getString("estado");
        if (estado != null) c.setEstado(EstadoCompra.fromString(estado));
        Timestamp ct = rs.getTimestamp("created_at");
        Timestamp ut = rs.getTimestamp("updated_at");
        if (ct != null) c.setCreatedAt(ct.toLocalDateTime());
        if (ut != null) c.setUpdatedAt(ut.toLocalDateTime());

        int provId = rs.getInt("proveedor_id");
        if (!rs.wasNull()) {
            ProveedorDTO p = new ProveedorDTO();
            p.setId(provId);
            p.setNombre(rs.getString("p_nombre"));
            p.setRucDni(rs.getString("p_ruc"));
            p.setTelefono(rs.getString("p_tel"));
            p.setDireccion(rs.getString("p_dir"));
            p.setCorreo(rs.getString("p_correo"));
            c.setProveedor(p);
        }
        int usrId = rs.getInt("user_id");
        if (!rs.wasNull()) {
            UsuarioDTO u = new UsuarioDTO();
            u.setId(usrId);
            u.setName(rs.getString("u_name"));
            u.setEmail(rs.getString("u_email"));
            c.setUsuario(u);
        }
        return c;
    }
}