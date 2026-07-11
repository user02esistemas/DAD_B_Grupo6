package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.UnidadMedidaDAO;
import com.pos.dto.UnidadMedidaDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de UnidadMedidaDAO.
 */
public class UnidadMedidaDAOImpl implements UnidadMedidaDAO {

    private static final String SELECT = "SELECT id, nombre, abreviatura, permite_decimales, created_at, updated_at FROM unidades_medida";

    @Override
    public Optional<UnidadMedidaDTO> findById(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar unidad de medida", e);
        }
        return Optional.empty();
    }

    @Override
    public List<UnidadMedidaDTO> findAll(String texto, int limit, int offset) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (nombre LIKE ? OR abreviatura LIKE ?) ");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
        }
        sql.append(" ORDER BY nombre OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        List<UnidadMedidaDTO> lista = new ArrayList<>();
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
            throw new RuntimeException("Error al listar unidades de medida", e);
        }
        return lista;
    }

    @Override
    public int countAll(String texto) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM unidades_medida WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (nombre LIKE ? OR abreviatura LIKE ?) ");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
        }
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar unidades", e);
        }
        return 0;
    }

    @Override
    public Integer insert(UnidadMedidaDTO u) {
        String sql = "INSERT INTO unidades_medida (nombre, abreviatura, permite_decimales, created_at, updated_at) VALUES (?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getAbreviatura());
            ps.setBoolean(3, u.getPermiteDecimales() != null && u.getPermiteDecimales());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar unidad", e);
        }
        return null;
    }

    @Override
    public boolean update(UnidadMedidaDTO u) {
        String sql = "UPDATE unidades_medida SET nombre = ?, abreviatura = ?, permite_decimales = ?, updated_at = GETDATE() WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getAbreviatura());
            ps.setBoolean(3, u.getPermiteDecimales() != null && u.getPermiteDecimales());
            ps.setInt(4, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar unidad", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM unidades_medida WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar unidad", e);
        }
    }

    @Override
    public boolean nombreExiste(String nombre, Integer excluirId) {
        String sql = "SELECT COUNT(*) FROM unidades_medida WHERE nombre = ? AND (? IS NULL OR id <> ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            if (excluirId == null) { ps.setNull(2, Types.INTEGER); ps.setNull(3, Types.INTEGER); }
            else { ps.setInt(2, excluirId); ps.setInt(3, excluirId); }
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return false;
    }

    @Override
    public boolean abreviaturaExiste(String abreviatura, Integer excluirId) {
        String sql = "SELECT COUNT(*) FROM unidades_medida WHERE abreviatura = ? AND (? IS NULL OR id <> ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, abreviatura);
            if (excluirId == null) { ps.setNull(2, Types.INTEGER); ps.setNull(3, Types.INTEGER); }
            else { ps.setInt(2, excluirId); ps.setInt(3, excluirId); }
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return false;
    }

    @Override
    public int countProductosUsando(Integer unidadMedidaId) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM productos WHERE unidad_medida_id = ?")) {
            ps.setInt(1, unidadMedidaId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return 0;
    }

    private UnidadMedidaDTO mapear(ResultSet rs) throws SQLException {
        UnidadMedidaDTO u = new UnidadMedidaDTO();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setAbreviatura(rs.getString("abreviatura"));
        u.setPermiteDecimales(rs.getBoolean("permite_decimales"));
        Timestamp c = rs.getTimestamp("created_at");
        Timestamp up = rs.getTimestamp("updated_at");
        if (c != null) u.setCreatedAt(c.toLocalDateTime());
        if (up != null) u.setUpdatedAt(up.toLocalDateTime());
        return u;
    }
}