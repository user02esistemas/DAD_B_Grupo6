package com.pos.dao;

import com.pos.dto.ClienteDTO;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Cliente.
 */
public interface ClienteDAO {

    Optional<ClienteDTO> findById(Integer id);

    List<ClienteDTO> findAll(String texto, int limit, int offset);

    List<ClienteDTO> buscar(String termino, int limite);

    int countAll(String texto);

    Integer insert(ClienteDTO c);

    boolean update(ClienteDTO c);

    boolean delete(Integer id);

    boolean existeVentasPorCliente(Integer clienteId);

    boolean emailExiste(String email, Integer excluirId);

    boolean documentoExiste(String documento, Integer excluirId);

    boolean telefonoExiste(String telefono, Integer excluirId);
}