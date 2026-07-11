package com.pos.dao;

import com.pos.dto.DevolucionDTO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Devolución.
 */
public interface DevolucionDAO {

    Optional<DevolucionDTO> findById(Integer id);

    List<DevolucionDTO> findAll(int limit, int offset);

    List<DevolucionDTO> findByFechaRange(LocalDateTime desde, LocalDateTime hasta);

    List<DevolucionDTO> findByVentaId(Integer ventaId);

    Integer insert(DevolucionDTO d);

    List<Object[]> productosMasDevueltos(LocalDateTime desde, LocalDateTime hasta, int limite);
}