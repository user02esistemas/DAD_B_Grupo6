package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.UsuarioDAO;
import com.pos.dto.UsuarioDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de UsuarioDAO.
 */
public class UsuarioDAOImpl implements UsuarioDAO {

    private static final String SELECT_BASE =
        "SELECT id, name, email, password, documento, direccion, telefono, " +
        "remember_token, email_verified_at, created_at, updated_at FROM users";

    @Override
    public Optional<UsuarioDTO> findById(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UsuarioDTO u = mapearBasico(rs);
                    cargarRolesYPermisos(cn, u);
                    return Optional.of(u);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<UsuarioDTO> findByEmail(String email) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UsuarioDTO u = mapearBasico(rs);
                    cargarRolesYPermisos(cn, u);
                    return Optional.of(u);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario por email", e);
        }
        return Optional.empty();
    }

    @Override
    public List<UsuarioDTO> findAll(String texto, int limit, int offset) {
        List<UsuarioDTO> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        if (texto != null && !texto.isBlank()) {
            sql.append(" WHERE name LIKE ? ");
        }
        sql.append(" ORDER BY id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            if (texto != null && !texto.isBlank()) ps.setString(i++, "%" + texto + "%");
            ps.setInt(i++, offset);
            ps.setInt(i, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearBasico(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar usuarios", e);
        }
        return lista;
    }

    @Override
    public int countAll(String texto) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM users");
        if (texto != null && !texto.isBlank()) sql.append(" WHERE name LIKE ?");
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            if (texto != null && !texto.isBlank()) ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar usuarios", e);
        }
        return 0;
    }

    @Override
    public Integer insert(UsuarioDTO u) {
        String sql = "INSERT INTO users (name, email, password, documento, direccion, telefono, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getDocumento());
            ps.setString(5, u.getDireccion());
            ps.setString(6, u.getTelefono());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar usuario", e);
        }
        return null;
    }

    @Override
    public boolean update(UsuarioDTO u) {
        String sql = "UPDATE users SET name = ?, email = ?, documento = ?, direccion = ?, telefono = ?, updated_at = GETDATE() WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getDocumento());
            ps.setString(4, u.getDireccion());
            ps.setString(5, u.getTelefono());
            ps.setInt(6, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar usuario", e);
        }
    }

    @Override
    public boolean updatePassword(Integer id, String nuevoHash) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("UPDATE users SET password = ?, updated_at = GETDATE() WHERE id = ?")) {
            ps.setString(1, nuevoHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar password", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar usuario", e);
        }
    }

    @Override
    public List<String> findRolesByUsuarioId(Integer usuarioId) {
        List<String> roles = new ArrayList<>();
        String sql = "SELECT r.name FROM roles r INNER JOIN model_has_roles m ON r.id = m.role_id " +
                     "WHERE m.model_id = ? AND m.model_type = 'App\\Models\\User'";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) roles.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener roles", e);
        }
        return roles;
    }

    @Override
    public List<String> findPermisosByUsuarioId(Integer usuarioId) {
        List<String> permisos = new ArrayList<>();
        String sql = "SELECT DISTINCT p.name FROM permissions p " +
                     "INNER JOIN role_has_permissions rp ON p.id = rp.permission_id " +
                     "INNER JOIN model_has_roles m ON rp.role_id = m.role_id " +
                     "WHERE m.model_id = ? AND m.model_type = 'App\\Models\\User' " +
                     "UNION " +
                     "SELECT p.name FROM permissions p " +
                     "INNER JOIN model_has_permissions mp ON p.id = mp.permission_id " +
                     "WHERE mp.model_id = ? AND mp.model_type = 'App\\Models\\User'";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) permisos.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener permisos", e);
        }
        return permisos;
    }

    @Override
    public boolean asignarRol(Integer usuarioId, Integer rolId) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "IF NOT EXISTS (SELECT 1 FROM model_has_roles WHERE role_id = ? AND model_id = ? AND model_type = 'App\\Models\\User') " +
                 "INSERT INTO model_has_roles (role_id, model_type, model_id) VALUES (?, 'App\\Models\\User', ?)")) {
            ps.setInt(1, rolId);
            ps.setInt(2, usuarioId);
            ps.setInt(3, rolId);
            ps.setInt(4, usuarioId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al asignar rol", e);
        }
    }

    @Override
    public boolean removerRoles(Integer usuarioId) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "DELETE FROM model_has_roles WHERE model_id = ? AND model_type = 'App\\Models\\User'")) {
            ps.setInt(1, usuarioId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al remover roles", e);
        }
    }

    @Override
    public List<String> findPermisosByRolId(Integer rolId) {
        List<String> permisos = new ArrayList<>();
        String sql = "SELECT p.name FROM permissions p INNER JOIN role_has_permissions rp ON p.id = rp.permission_id WHERE rp.role_id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, rolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) permisos.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener permisos del rol", e);
        }
        return permisos;
    }

    @Override
    public boolean emailExiste(String email, Integer excluirId) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ? AND (? IS NULL OR id <> ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            if (excluirId == null) { ps.setNull(2, Types.INTEGER); ps.setNull(3, Types.INTEGER); }
            else { ps.setInt(2, excluirId); ps.setInt(3, excluirId); }
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return false;
    }

    @Override
    public boolean documentoExiste(String documento, Integer excluirId) {
        String sql = "SELECT COUNT(*) FROM users WHERE documento = ? AND (? IS NULL OR id <> ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, documento);
            if (excluirId == null) { ps.setNull(2, Types.INTEGER); ps.setNull(3, Types.INTEGER); }
            else { ps.setInt(2, excluirId); ps.setInt(3, excluirId); }
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return false;
    }

    @Override
    public boolean telefonoExiste(String telefono, Integer excluirId) {
        String sql = "SELECT COUNT(*) FROM users WHERE telefono = ? AND (? IS NULL OR id <> ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, telefono);
            if (excluirId == null) { ps.setNull(2, Types.INTEGER); ps.setNull(3, Types.INTEGER); }
            else { ps.setInt(2, excluirId); ps.setInt(3, excluirId); }
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return false;
    }

    private void cargarRolesYPermisos(Connection cn, UsuarioDTO u) throws SQLException {
        u.setRoles(findRolesByUsuarioId(u.getId()));
        u.setPermisos(findPermisosByUsuarioId(u.getId()));
    }

    private UsuarioDTO mapearBasico(ResultSet rs) throws SQLException {
        UsuarioDTO u = new UsuarioDTO();
        u.setId(rs.getInt("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setDocumento(rs.getString("documento"));
        u.setDireccion(rs.getString("direccion"));
        u.setTelefono(rs.getString("telefono"));
        u.setRememberToken(rs.getString("remember_token"));
        Timestamp ev = rs.getTimestamp("email_verified_at");
        Timestamp c = rs.getTimestamp("created_at");
        Timestamp up = rs.getTimestamp("updated_at");
        if (ev != null) u.setEmailVerifiedAt(ev.toLocalDateTime());
        if (c != null) u.setCreatedAt(c.toLocalDateTime());
        if (up != null) u.setUpdatedAt(up.toLocalDateTime());
        return u;
    }
}