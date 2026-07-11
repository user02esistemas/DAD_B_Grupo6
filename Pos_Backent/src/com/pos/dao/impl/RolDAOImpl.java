package com.pos.dao.impl;

import com.pos.config.ConexionBD;
import com.pos.dao.RolDAO;
import com.pos.dto.RolDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RolDAOImpl implements RolDAO {

    @Override
    public RolDTO findById(Integer id) {
        String sql = "SELECT id, name, guard_name FROM roles WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RolDTO r = new RolDTO();
                    r.setId(rs.getInt("id"));
                    r.setName(rs.getString("name"));
                    r.setGuardName(rs.getString("guard_name"));
                    return r;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar rol", e);
        }
        return null;
    }

    @Override
    public List<RolDTO> findAll() {
        List<RolDTO> lista = new ArrayList<>();
        String sql = "SELECT id, name, guard_name FROM roles ORDER BY name";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RolDTO r = new RolDTO();
                r.setId(rs.getInt("id"));
                r.setName(rs.getString("name"));
                r.setGuardName(rs.getString("guard_name"));
                lista.add(r);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar roles", e);
        }
        return lista;
    }

    @Override
    public List<RolDTO> findAllWithCounts() {
        List<RolDTO> lista = new ArrayList<>();
        String sql = "SELECT r.id, r.name, r.guard_name, " +
                     "(SELECT COUNT(*) FROM model_has_roles m WHERE m.role_id = r.id) AS users_count, " +
                     "(SELECT COUNT(*) FROM role_has_permissions p WHERE p.role_id = r.id) AS perms_count " +
                     "FROM roles r ORDER BY r.name";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RolDTO r = new RolDTO();
                r.setId(rs.getInt("id"));
                r.setName(rs.getString("name"));
                r.setGuardName(rs.getString("guard_name"));
                r.setUsersCount(rs.getInt("users_count"));
                r.setPermissionsCount(rs.getInt("perms_count"));
                lista.add(r);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar roles con conteo", e);
        }
        return lista;
    }
}