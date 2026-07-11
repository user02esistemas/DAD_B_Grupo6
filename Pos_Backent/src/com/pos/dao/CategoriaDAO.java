package com.pos.dao;

import com.pos.dto.CategoriaDTO;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Categoría.
 */
public interface CategoriaDAO {

    Optional<CategoriaDTO> findById(Integer id);

    List<CategoriaDTO> findAll(String texto, Boolean estado, int limit, int offset);

    int countAll(String texto, Boolean estado);

    List<CategoriaDTO> findActivas();

    Integer insert(CategoriaDTO c);

    boolean update(CategoriaDTO c);

    boolean delete(Integer id);

    boolean existeNombre(String nombre, Integer excluirId);
}