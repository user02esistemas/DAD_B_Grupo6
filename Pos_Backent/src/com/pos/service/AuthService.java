package com.pos.service;

import com.pos.dao.UsuarioDAO;
import com.pos.dto.UsuarioDTO;
import com.pos.exception.ServiceException;
import com.pos.util.PasswordUtil;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de autenticación y gestión de usuarios.
 */
public class AuthService {

    private final UsuarioDAO usuarioDAO;

    public AuthService() {
        this.usuarioDAO = com.pos.dao.DAOFactory.get(UsuarioDAO.class);
    }

    /**
     * Autentica un usuario por email y password.
     */
    public UsuarioDTO login(String email, String password) {
        if (email == null || email.isBlank()) {
            throw new ServiceException("El email es obligatorio");
        }
        if (password == null || password.isBlank()) {
            throw new ServiceException("La contraseña es obligatoria");
        }
        Optional<UsuarioDTO> opt = usuarioDAO.findByEmail(email.trim().toLowerCase());
        if (opt.isEmpty()) {
            throw new ServiceException("Credenciales inválidas");
        }
        UsuarioDTO u = opt.get();
        if (!PasswordUtil.verificar(password, u.getPassword())) {
            throw new ServiceException("Credenciales inválidas");
        }
        return u;
    }

    public Optional<UsuarioDTO> findById(Integer id) {
        return usuarioDAO.findById(id);
    }

    public List<UsuarioDTO> listar(String texto, int pagina, int porPagina) {
        int offset = (pagina - 1) * porPagina;
        return usuarioDAO.findAll(texto, porPagina, offset);
    }

    public int contar(String texto) {
        return usuarioDAO.countAll(texto);
    }

    public Integer crear(UsuarioDTO u, List<Integer> rolesIds) {
        validarUsuario(u, null);
        Integer id = usuarioDAO.insert(u);
        if (rolesIds != null) {
            usuarioDAO.removerRoles(id);
            for (Integer rolId : rolesIds) {
                usuarioDAO.asignarRol(id, rolId);
            }
        }
        return id;
    }

    public boolean actualizar(UsuarioDTO u, String nuevoPassword, List<Integer> rolesIds) {
        validarUsuario(u, u.getId());
        boolean ok = usuarioDAO.update(u);
        if (ok && nuevoPassword != null && !nuevoPassword.isBlank()) {
            usuarioDAO.updatePassword(u.getId(), PasswordUtil.hash(nuevoPassword));
        }
        if (ok && rolesIds != null) {
            usuarioDAO.removerRoles(u.getId());
            for (Integer rolId : rolesIds) {
                usuarioDAO.asignarRol(u.getId(), rolId);
            }
        }
        return ok;
    }

    public boolean eliminar(Integer id, Integer idUsuarioActual) {
        if (id.equals(idUsuarioActual)) {
            throw new ServiceException("No puedes eliminar tu propia cuenta");
        }
        return usuarioDAO.delete(id);
    }

    private void validarUsuario(UsuarioDTO u, Integer excluirId) {
        com.pos.util.ValidationUtil.requireNonEmpty(u.getName(), "nombre");
        com.pos.util.ValidationUtil.requireEmail(u.getEmail());
        if (u.getPassword() != null && !u.getPassword().isBlank() && u.getPassword().length() < 8) {
            throw new com.pos.exception.ValidationException("La contraseña debe tener al menos 8 caracteres");
        }
        com.pos.util.ValidationUtil.requireNonEmpty(u.getDocumento(), "documento");
        com.pos.util.ValidationUtil.requireDocumento(u.getDocumento());
        com.pos.util.ValidationUtil.requireNonEmpty(u.getDireccion(), "direccion");
        com.pos.util.ValidationUtil.requireNonEmpty(u.getTelefono(), "telefono");
        com.pos.util.ValidationUtil.requireTelefono(u.getTelefono());

        if (usuarioDAO.emailExiste(u.getEmail(), excluirId)) {
            throw new com.pos.exception.ValidationException("El correo electrónico ya existe");
        }
        if (usuarioDAO.documentoExiste(u.getDocumento(), excluirId)) {
            throw new com.pos.exception.ValidationException("El documento ya existe");
        }
        if (usuarioDAO.telefonoExiste(u.getTelefono(), excluirId)) {
            throw new com.pos.exception.ValidationException("El teléfono ya existe");
        }
    }
}