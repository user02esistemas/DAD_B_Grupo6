package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.PermisoDAO;
import com.pos.dto.PermisoDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PermisoDAOImpl implements PermisoDAO {

    @Override
    public List<PermisoDTO> findAll() {
        List<PermisoDTO> lista = new ArrayList<>();
        String sql = "SELECT id, name, guard_name FROM permissions ORDER BY name";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PermisoDTO p = new PermisoDTO();
                p.setId(rs.getInt("id"));
                p.setName(rs.getString("name"));
                p.setGuardName(rs.getString("guard_name"));
                lista.add(p);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar permisos", e);
        }
        return lista;
    }
}