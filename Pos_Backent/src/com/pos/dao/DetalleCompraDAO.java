package com.pos.dao;

import com.pos.dto.DetalleCompraDTO;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO de DetalleCompra.
 */
public interface DetalleCompraDAO {

    List<DetalleCompraDTO> findByCompraId(Integer compraId);

    Integer insert(DetalleCompraDTO d);

    boolean deleteByCompraId(Integer compraId);

    List<Object[]> productosMasComprados(LocalDateTime desde, LocalDateTime hasta, int limite);
}