package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.ConfiguracionDAO;
import com.pos.dto.ConfiguracionDTO;

import java.sql.*;
import java.util.Optional;

public class ConfiguracionDAOImpl implements ConfiguracionDAO {

    private static final String SELECT = "SELECT id, nombre_sistema, logo, direccion, telefono, correo, igv, created_at, updated_at FROM configuracions";

    @Override
    public Optional<ConfiguracionDTO> find() {
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return Optional.of(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al cargar configuración", e);
        }
        return Optional.empty();
    }

    @Override
    public boolean save(ConfiguracionDTO c) {
        String sql = "INSERT INTO configuracions (nombre_sistema, logo, direccion, telefono, correo, igv, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, GETDATE(), GETDATE())";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombreSistema());
            ps.setString(2, c.getLogo());
            ps.setString(3, c.getDireccion());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getCorreo());
            ps.setBigDecimal(6, c.getIgv());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar configuración", e);
        }
    }

    @Override
    public boolean update(ConfiguracionDTO c) {
        String sql = "UPDATE configuracions SET nombre_sistema = ?, logo = ?, direccion = ?, telefono = ?, correo = ?, igv = ?, updated_at = GETDATE() WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombreSistema());
            ps.setString(2, c.getLogo());
            ps.setString(3, c.getDireccion());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getCorreo());
            ps.setBigDecimal(6, c.getIgv());
            ps.setInt(7, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar configuración", e);
        }
    }

    private ConfiguracionDTO mapear(ResultSet rs) throws SQLException {
        ConfiguracionDTO c = new ConfiguracionDTO();
        c.setId(rs.getInt("id"));
        c.setNombreSistema(rs.getString("nombre_sistema"));
        c.setLogo(rs.getString("logo"));
        c.setDireccion(rs.getString("direccion"));
        c.setTelefono(rs.getString("telefono"));
        c.setCorreo(rs.getString("correo"));
        c.setIgv(rs.getBigDecimal("igv"));
        Timestamp ct = rs.getTimestamp("created_at");
        Timestamp ut = rs.getTimestamp("updated_at");
        if (ct != null) c.setCreatedAt(ct.toLocalDateTime());
        if (ut != null) c.setUpdatedAt(ut.toLocalDateTime());
        return c;
    }
}