package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.VentaDAO;
import com.pos.dto.ClienteDTO;
import com.pos.dto.UsuarioDTO;
import com.pos.dto.VentaDTO;
import com.pos.enums.EstadoVenta;
import com.pos.enums.MetodoPago;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VentaDAOImpl implements VentaDAO {

    private static final String SELECT_BASE =
        "SELECT v.id, v.user_id, v.cliente_id, v.fecha, v.metodo_pago, v.total, v.estado, v.created_at, v.updated_at, " +
        "u.name AS u_name, u.email AS u_email, u.documento AS u_doc, " +
        "c.nombre AS c_nombre, c.email AS c_email, c.documento AS c_doc, c.telefono AS c_tel, c.direccion AS c_dir " +
        "FROM ventas v " +
        "LEFT JOIN users u ON v.user_id = u.id " +
        "LEFT JOIN clientes c ON v.cliente_id = c.id";

    @Override
    public Optional<VentaDTO> findById(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE v.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs, true));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar venta", e);
        }
        return Optional.empty();
    }

    @Override
    public List<VentaDTO> findAll(String search, String estado, LocalDateTime fechaDesde, LocalDateTime fechaHasta, int limit, int offset) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            sql.append(" AND (CAST(v.id AS NVARCHAR(20)) LIKE ? OR u.name LIKE ? OR c.nombre LIKE ?) ");
            String s = "%" + search + "%";
            params.add(s); params.add(s); params.add(s);
        }
        if (estado != null && !estado.isBlank()) {
            sql.append(" AND v.estado = ? ");
            params.add(estado);
        }
        if (fechaDesde != null) {
            sql.append(" AND CAST(v.fecha AS DATE) >= CAST(? AS DATE) ");
            params.add(Timestamp.valueOf(fechaDesde));
        }
        if (fechaHasta != null) {
            sql.append(" AND CAST(v.fecha AS DATE) <= CAST(? AS DATE) ");
            params.add(Timestamp.valueOf(fechaHasta));
        }
        sql.append(" ORDER BY v.created_at DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        List<VentaDTO> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            ps.setInt(i++, offset);
            ps.setInt(i, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs, false));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar ventas", e);
        }
        return lista;
    }

    @Override
    public int countAll(String search, String estado, LocalDateTime fechaDesde, LocalDateTime fechaHasta) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM ventas v LEFT JOIN users u ON v.user_id = u.id LEFT JOIN clientes c ON v.cliente_id = c.id WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            sql.append(" AND (CAST(v.id AS NVARCHAR(20)) LIKE ? OR u.name LIKE ? OR c.nombre LIKE ?) ");
            String s = "%" + search + "%";
            params.add(s); params.add(s); params.add(s);
        }
        if (estado != null && !estado.isBlank()) {
            sql.append(" AND v.estado = ? ");
            params.add(estado);
        }
        if (fechaDesde != null) { sql.append(" AND CAST(v.fecha AS DATE) >= CAST(? AS DATE) "); params.add(Timestamp.valueOf(fechaDesde)); }
        if (fechaHasta != null) { sql.append(" AND CAST(v.fecha AS DATE) <= CAST(? AS DATE) "); params.add(Timestamp.valueOf(fechaHasta)); }
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar ventas", e);
        }
        return 0;
    }

    @Override
    public List<VentaDTO> findByFechaRange(LocalDateTime desde, LocalDateTime hasta, String estado) {
        List<VentaDTO> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE v.fecha BETWEEN ? AND ? ");
        List<Object> params = new ArrayList<>();
        params.add(Timestamp.valueOf(desde));
        params.add(Timestamp.valueOf(hasta));
        if (estado != null) {
            sql.append(" AND v.estado = ? ");
            params.add(estado);
        }
        sql.append(" ORDER BY v.fecha DESC");
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs, false));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar ventas por rango", e);
        }
        return lista;
    }

    @Override
    public Integer insert(VentaDTO v) {
        String sql = "INSERT INTO ventas (user_id, cliente_id, fecha, metodo_pago, total, estado, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.getUserId());
            if (v.getClienteId() == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, v.getClienteId());
            ps.setTimestamp(3, Timestamp.valueOf(v.getFecha()));
            ps.setString(4, v.getMetodoPagoString());
            ps.setBigDecimal(5, v.getTotal());
            ps.setString(6, v.getEstado() == null ? EstadoVenta.PENDIENTE.getValor() : v.getEstado().getValor());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar venta", e);
        }
        return null;
    }

    @Override
    public boolean update(VentaDTO v) {
        String sql = "UPDATE ventas SET cliente_id = ?, fecha = ?, metodo_pago = ?, total = ?, estado = ?, updated_at = GETDATE() WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            if (v.getClienteId() == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, v.getClienteId());
            ps.setTimestamp(2, Timestamp.valueOf(v.getFecha()));
            ps.setString(3, v.getMetodoPagoString());
            ps.setBigDecimal(4, v.getTotal());
            ps.setString(5, v.getEstado().getValor());
            ps.setInt(6, v.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar venta", e);
        }
    }

    @Override
    public boolean updateEstado(Integer id, String estado) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE ventas SET estado = ?, updated_at = GETDATE() WHERE id = ?")) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al cambiar estado de venta", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM ventas WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar venta", e);
        }
    }

    @Override
    public BigDecimal totalVentasHoy() {
        return scalarDecimal("SELECT ISNULL(SUM(total), 0) FROM ventas WHERE estado = 'completada' AND CAST(created_at AS DATE) = CAST(GETDATE() AS DATE)");
    }

    @Override
    public BigDecimal totalVentasAyer() {
        return scalarDecimal("SELECT ISNULL(SUM(total), 0) FROM ventas WHERE estado = 'completada' AND CAST(created_at AS DATE) = CAST(DATEADD(DAY, -1, GETDATE()) AS DATE)");
    }

    @Override
    public BigDecimal totalComprasHoy() {
        return scalarDecimal("SELECT ISNULL(SUM(total), 0) FROM compras WHERE (estado IS NULL OR estado <> 'anulado') AND CAST(created_at AS DATE) = CAST(GETDATE() AS DATE)");
    }

    @Override
    public BigDecimal totalComprasAyer() {
        return scalarDecimal("SELECT ISNULL(SUM(total), 0) FROM compras WHERE (estado IS NULL OR estado <> 'anulado') AND CAST(created_at AS DATE) = CAST(DATEADD(DAY, -1, GETDATE()) AS DATE)");
    }

    @Override
    public int countVentasPendientes() {
        return scalarInt("SELECT COUNT(*) FROM ventas WHERE estado = 'pendiente'");
    }

    @Override
    public int countProductosBajoStock(int limite) {
        return scalarInt("SELECT COUNT(*) FROM productos WHERE stock <= 10");
    }

    @Override
    public List<Object[]> ventasPorDiaUltimos7Dias() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT CAST(created_at AS DATE) AS dia, ISNULL(SUM(total), 0) AS total " +
                     "FROM ventas WHERE estado = 'completada' " +
                     "AND created_at >= DATEADD(DAY, -6, CAST(GETDATE() AS DATE)) " +
                     "GROUP BY CAST(created_at AS DATE) ORDER BY dia";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Object[]{rs.getDate("dia"), rs.getBigDecimal("total")});
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener ventas por dia", e);
        }
        return lista;
    }

    @Override
    public List<VentaDTO> ventasPorMetodoPago(LocalDateTime desde, LocalDateTime hasta) {
        List<VentaDTO> lista = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE v.estado = 'completada' AND v.fecha BETWEEN ? AND ? ORDER BY v.fecha DESC";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs, false));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return lista;
    }

    private BigDecimal scalarDecimal(String sql) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return BigDecimal.ZERO;
    }

    private int scalarInt(String sql) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return 0;
    }

    private VentaDTO mapear(ResultSet rs, boolean cargarTodo) throws SQLException {
        VentaDTO v = new VentaDTO();
        v.setId(rs.getInt("id"));
        v.setUserId(rs.getInt("user_id"));
        int clienteId = rs.getInt("cliente_id");
        if (!rs.wasNull()) v.setClienteId(clienteId);
        Timestamp f = rs.getTimestamp("fecha");
        if (f != null) v.setFecha(f.toLocalDateTime());
        v.setMetodoPagoString(rs.getString("metodo_pago"));
        v.setTotal(rs.getBigDecimal("total"));
        String estado = rs.getString("estado");
        if (estado != null) v.setEstado(EstadoVenta.fromString(estado));
        Timestamp c = rs.getTimestamp("created_at");
        Timestamp u = rs.getTimestamp("updated_at");
        if (c != null) v.setCreatedAt(c.toLocalDateTime());
        if (u != null) v.setUpdatedAt(u.toLocalDateTime());

        // Vendedor
        int userId = rs.getInt("user_id");
        if (!rs.wasNull()) {
            UsuarioDTO usr = new UsuarioDTO();
            usr.setId(userId);
            usr.setName(rs.getString("u_name"));
            usr.setEmail(rs.getString("u_email"));
            usr.setDocumento(rs.getString("u_doc"));
            v.setVendedor(usr);
        }
        // Cliente
        if (!rs.wasNull() && clienteId > 0) {
            ClienteDTO cli = new ClienteDTO();
            cli.setId(clienteId);
            cli.setNombre(rs.getString("c_nombre"));
            cli.setEmail(rs.getString("c_email"));
            cli.setDocumento(rs.getString("c_doc"));
            cli.setTelefono(rs.getString("c_tel"));
            cli.setDireccion(rs.getString("c_dir"));
            v.setCliente(cli);
        }
        return v;
    }
}