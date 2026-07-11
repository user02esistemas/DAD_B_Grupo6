package com.pos.dao;

import com.pos.dto.UnidadMedidaDTO;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Unidad de Medida.
 */
public interface UnidadMedidaDAO {

    Optional<UnidadMedidaDTO> findById(Integer id);

    List<UnidadMedidaDTO> findAll(String texto, int limit, int offset);

    int countAll(String texto);

    Integer insert(UnidadMedidaDTO u);

    boolean update(UnidadMedidaDTO u);

    boolean delete(Integer id);

    boolean nombreExiste(String nombre, Integer excluirId);

    boolean abreviaturaExiste(String abreviatura, Integer excluirId);

    int countProductosUsando(Integer unidadMedidaId);
}