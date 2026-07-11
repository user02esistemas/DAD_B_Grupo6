package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.ClienteDAO;
import com.pos.dto.ClienteDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAOImpl implements ClienteDAO {

    private static final String SELECT = "SELECT id, nombre, email, documento, telefono, direccion, created_at, updated_at FROM clientes";

    @Override
    public Optional<ClienteDTO> findById(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar cliente", e);
        }
        return Optional.empty();
    }

    @Override
    public List<ClienteDTO> findAll(String texto, int limit, int offset) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (nombre LIKE ? OR email LIKE ? OR documento LIKE ?) ");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
        }
        sql.append(" ORDER BY nombre OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        List<ClienteDTO> lista = new ArrayList<>();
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
            throw new RuntimeException("Error al listar clientes", e);
        }
        return lista;
    }

    @Override
    public List<ClienteDTO> buscar(String termino, int limite) {
        List<ClienteDTO> lista = new ArrayList<>();
        String sql = SELECT + " WHERE nombre LIKE ? OR documento LIKE ? OR email LIKE ? ORDER BY nombre OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + termino + "%");
            ps.setString(2, "%" + termino + "%");
            ps.setString(3, "%" + termino + "%");
            ps.setInt(4, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar clientes", e);
        }
        return lista;
    }

    @Override
    public int countAll(String texto) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM clientes WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (nombre LIKE ? OR email LIKE ? OR documento LIKE ?) ");
            params.add("%" + texto + "%");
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
            throw new RuntimeException("Error al contar clientes", e);
        }
        return 0;
    }

    @Override
    public Integer insert(ClienteDTO c) {
        String sql = "INSERT INTO clientes (nombre, email, documento, telefono, direccion, created_at, updated_at) VALUES (?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getDocumento());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getDireccion());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar cliente", e);
        }
        return null;
    }

    @Override
    public boolean update(ClienteDTO c) {
        String sql = "UPDATE clientes SET nombre = ?, email = ?, documento = ?, telefono = ?, direccion = ?, updated_at = GETDATE() WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getDocumento());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getDireccion());
            ps.setInt(6, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar cliente", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM clientes WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar cliente", e);
        }
    }

    @Override
    public boolean existeVentasPorCliente(Integer clienteId) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM ventas WHERE cliente_id = ?")) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    @Override
    public boolean emailExiste(String email, Integer excluirId) {
        String sql = "SELECT COUNT(*) FROM clientes WHERE email = ? AND (? IS NULL OR id <> ?)";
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
        String sql = "SELECT COUNT(*) FROM clientes WHERE documento = ? AND (? IS NULL OR id <> ?)";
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
        String sql = "SELECT COUNT(*) FROM clientes WHERE telefono = ? AND (? IS NULL OR id <> ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, telefono);
            if (excluirId == null) { ps.setNull(2, Types.INTEGER); ps.setNull(3, Types.INTEGER); }
            else { ps.setInt(2, excluirId); ps.setInt(3, excluirId); }
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return false;
    }

    private ClienteDTO mapear(ResultSet rs) throws SQLException {
        ClienteDTO c = new ClienteDTO();
        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        c.setEmail(rs.getString("email"));
        c.setDocumento(rs.getString("documento"));
        c.setTelefono(rs.getString("telefono"));
        c.setDireccion(rs.getString("direccion"));
        Timestamp ct = rs.getTimestamp("created_at");
        Timestamp ut = rs.getTimestamp("updated_at");
        if (ct != null) c.setCreatedAt(ct.toLocalDateTime());
        if (ut != null) c.setUpdatedAt(ut.toLocalDateTime());
        return c;
    }
}