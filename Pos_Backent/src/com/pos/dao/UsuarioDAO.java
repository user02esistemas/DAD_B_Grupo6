package com.pos.dao;

import com.pos.dto.UsuarioDTO;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Usuario.
 */
public interface UsuarioDAO {

    Optional<UsuarioDTO> findById(Integer id);

    Optional<UsuarioDTO> findByEmail(String email);

    List<UsuarioDTO> findAll(String texto, int limit, int offset);

    int countAll(String texto);

    Integer insert(UsuarioDTO u);

    boolean update(UsuarioDTO u);

    boolean updatePassword(Integer id, String nuevoHash);

    boolean delete(Integer id);

    // Roles y permisos
    List<String> findRolesByUsuarioId(Integer usuarioId);

    List<String> findPermisosByUsuarioId(Integer usuarioId);

    boolean asignarRol(Integer usuarioId, Integer rolId);

    boolean removerRoles(Integer usuarioId);

    List<String> findPermisosByRolId(Integer rolId);

    // Helpers
    boolean emailExiste(String email, Integer excluirId);

    boolean documentoExiste(String documento, Integer excluirId);

    boolean telefonoExiste(String telefono, Integer excluirId);
}