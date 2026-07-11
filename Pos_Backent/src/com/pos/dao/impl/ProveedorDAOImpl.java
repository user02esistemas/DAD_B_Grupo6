package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.ProveedorDAO;
import com.pos.dto.ProveedorDTO;
import com.pos.dto.TipoProveedorDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProveedorDAOImpl implements ProveedorDAO {

    private static final String SELECT_BASE =
        "SELECT p.id, p.nombre, p.ruc_dni, p.telefono, p.direccion, p.correo, p.observaciones, " +
        "p.TipoProveedor_id, p.created_at, p.updated_at, " +
        "tp.id AS tp_id, tp.name AS tp_name " +
        "FROM provedors p LEFT JOIN tipo_proveedors tp ON p.TipoProveedor_id = tp.id";

    @Override
    public Optional<ProveedorDTO> findById(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BASE + " WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar proveedor", e);
        }
        return Optional.empty();
    }

    @Override
    public List<ProveedorDTO> findAll(String texto, Integer tipoProveedorId, int limit, int offset) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (p.nombre LIKE ? OR p.ruc_dni LIKE ? OR p.correo LIKE ?) ");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
        }
        if (tipoProveedorId != null) {
            sql.append(" AND p.TipoProveedor_id = ? ");
            params.add(tipoProveedorId);
        }
        sql.append(" ORDER BY p.nombre OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        List<ProveedorDTO> lista = new ArrayList<>();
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
            throw new RuntimeException("Error al listar proveedores", e);
        }
        return lista;
    }

    @Override
    public List<ProveedorDTO> buscar(String termino, int limite) {
        List<ProveedorDTO> lista = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE p.nombre LIKE ? OR p.ruc_dni LIKE ? ORDER BY p.nombre OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + termino + "%");
            ps.setString(2, "%" + termino + "%");
            ps.setInt(3, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar proveedores", e);
        }
        return lista;
    }

    @Override
    public int countAll(String texto, Integer tipoProveedorId) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM provedors WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (nombre LIKE ? OR ruc_dni LIKE ? OR correo LIKE ?) ");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
            params.add("%" + texto + "%");
        }
        if (tipoProveedorId != null) {
            sql.append(" AND TipoProveedor_id = ? ");
            params.add(tipoProveedorId);
        }
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar proveedores", e);
        }
        return 0;
    }

    @Override
    public Integer insert(ProveedorDTO p) {
        String sql = "INSERT INTO provedors (nombre, ruc_dni, telefono, direccion, correo, observaciones, TipoProveedor_id, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getRucDni());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getCorreo());
            ps.setString(6, p.getObservaciones());
            ps.setInt(7, p.getTipoProveedorId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar proveedor", e);
        }
        return null;
    }

    @Override
    public boolean update(ProveedorDTO p) {
        String sql = "UPDATE provedors SET nombre = ?, ruc_dni = ?, telefono = ?, direccion = ?, correo = ?, observaciones = ?, TipoProveedor_id = ?, updated_at = GETDATE() WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getRucDni());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getDireccion());
            ps.setString(5, p.getCorreo());
            ps.setString(6, p.getObservaciones());
            ps.setInt(7, p.getTipoProveedorId());
            ps.setInt(8, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar proveedor", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM provedors WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar proveedor", e);
        }
    }

    @Override
    public int countComprasPorProveedor(Integer proveedorId) {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM compras WHERE proveedor_id = ?")) {
            ps.setInt(1, proveedorId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar compras del proveedor", e);
        }
        return 0;
    }

    @Override
    public boolean rucDniExiste(String rucDni, Integer excluirId) {
        String sql = "SELECT COUNT(*) FROM provedors WHERE ruc_dni = ? AND (? IS NULL OR id <> ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, rucDni);
            if (excluirId == null) { ps.setNull(2, Types.INTEGER); ps.setNull(3, Types.INTEGER); }
            else { ps.setInt(2, excluirId); ps.setInt(3, excluirId); }
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1) > 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return false;
    }

    private ProveedorDTO mapear(ResultSet rs) throws SQLException {
        ProveedorDTO p = new ProveedorDTO();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setRucDni(rs.getString("ruc_dni"));
        p.setTelefono(rs.getString("telefono"));
        p.setDireccion(rs.getString("direccion"));
        p.setCorreo(rs.getString("correo"));
        p.setObservaciones(rs.getString("observaciones"));
        p.setTipoProveedorId(rs.getInt("TipoProveedor_id"));
        Timestamp c = rs.getTimestamp("created_at");
        Timestamp u = rs.getTimestamp("updated_at");
        if (c != null) p.setCreatedAt(c.toLocalDateTime());
        if (u != null) p.setUpdatedAt(u.toLocalDateTime());
        int tpId = rs.getInt("tp_id");
        if (!rs.wasNull()) {
            TipoProveedorDTO t = new TipoProveedorDTO();
            t.setId(tpId);
            t.setName(rs.getString("tp_name"));
            p.setTipoProveedor(t);
        }
        return p;
    }
}