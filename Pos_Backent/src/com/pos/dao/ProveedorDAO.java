package com.pos.dao;

import com.pos.dto.ProveedorDTO;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Proveedor.
 */
public interface ProveedorDAO {

    Optional<ProveedorDTO> findById(Integer id);

    List<ProveedorDTO> findAll(String texto, Integer tipoProveedorId, int limit, int offset);

    List<ProveedorDTO> buscar(String termino, int limite);

    int countAll(String texto, Integer tipoProveedorId);

    Integer insert(ProveedorDTO p);

    boolean update(ProveedorDTO p);

    boolean delete(Integer id);

    int countComprasPorProveedor(Integer proveedorId);

    boolean rucDniExiste(String rucDni, Integer excluirId);
}