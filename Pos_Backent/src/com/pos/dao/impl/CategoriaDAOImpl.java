package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.CategoriaDAO;
import com.pos.dto.CategoriaDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC (SQL Server) de CategoriaDAO.
 */
public class CategoriaDAOImpl implements CategoriaDAO {

    private static final String SELECT = "SELECT id, nombre, descripcion, estado, created_at, updated_at FROM categorias";
    private static final String SELECT_BY_ID = SELECT + " WHERE id = ?";

    @Override
    public Optional<CategoriaDTO> findById(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar categoria por id", e);
        }
        return Optional.empty();
    }

    @Override
    public List<CategoriaDTO> findAll(String texto, Boolean estado, int limit, int offset) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (nombre LIKE ? OR CAST(id AS NVARCHAR(20)) LIKE ?) ");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
        }
        if (estado != null) {
            sql.append(" AND estado = ? ");
            params.add(estado ? 1 : 0);
        }
        sql.append(" ORDER BY id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        List<CategoriaDTO> lista = new ArrayList<>();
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
            throw new RuntimeException("Error al listar categorias", e);
        }
        return lista;
    }

    @Override
    public int countAll(String texto, Boolean estado) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM categorias WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (nombre LIKE ? OR CAST(id AS NVARCHAR(20)) LIKE ?) ");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
        }
        if (estado != null) {
            sql.append(" AND estado = ? ");
            params.add(estado ? 1 : 0);
        }
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar categorias", e);
        }
        return 0;
    }

    @Override
    public List<CategoriaDTO> findActivas() {
        List<CategoriaDTO> lista = new ArrayList<>();
        String sql = SELECT + " WHERE estado = 1 ORDER BY nombre";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar categorias activas", e);
        }
        return lista;
    }

    @Override
    public Integer insert(CategoriaDTO c) {
        String sql = "INSERT INTO categorias (nombre, descripcion, estado, created_at, updated_at) VALUES (?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.setBoolean(3, c.getEstado() == null ? Boolean.TRUE : c.getEstado());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar categoria", e);
        }
        return null;
    }

    @Override
    public boolean update(CategoriaDTO c) {
        String sql = "UPDATE categorias SET nombre = ?, descripcion = ?, estado = ?, updated_at = GETDATE() WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.setBoolean(3, c.getEstado() == null ? Boolean.TRUE : c.getEstado());
            ps.setInt(4, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar categoria", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM categorias WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar categoria", e);
        }
    }

    @Override
    public boolean existeNombre(String nombre, Integer excluirId) {
        String sql = "SELECT COUNT(*) FROM categorias WHERE nombre = ? AND (? IS NULL OR id <> ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            if (excluirId == null) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(2, excluirId);
                ps.setInt(3, excluirId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al validar nombre de categoria", e);
        }
        return false;
    }

    private CategoriaDTO mapear(ResultSet rs) throws SQLException {
        CategoriaDTO c = new CategoriaDTO();
        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        c.setDescripcion(rs.getString("descripcion"));
        c.setEstado(rs.getBoolean("estado"));
        Timestamp cAt = rs.getTimestamp("created_at");
        Timestamp uAt = rs.getTimestamp("updated_at");
        if (cAt != null) c.setCreatedAt(cAt.toLocalDateTime());
        if (uAt != null) c.setUpdatedAt(uAt.toLocalDateTime());
        return c;
    }
}