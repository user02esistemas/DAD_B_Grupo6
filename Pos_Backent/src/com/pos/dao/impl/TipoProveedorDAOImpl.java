package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.TipoProveedorDAO;
import com.pos.dto.TipoProveedorDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TipoProveedorDAOImpl implements TipoProveedorDAO {

    @Override
    public List<TipoProveedorDTO> findAll() {
        List<TipoProveedorDTO> lista = new ArrayList<>();
        String sql = "SELECT id, name, created_at, updated_at FROM tipo_proveedors ORDER BY name";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TipoProveedorDTO t = new TipoProveedorDTO();
                t.setId(rs.getInt("id"));
                t.setName(rs.getString("name"));
                Timestamp c = rs.getTimestamp("created_at");
                Timestamp u = rs.getTimestamp("updated_at");
                if (c != null) t.setCreatedAt(c.toLocalDateTime());
                if (u != null) t.setUpdatedAt(u.toLocalDateTime());
                lista.add(t);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar tipos de proveedor", e);
        }
        return lista;
    }
}