package com.pos.dao;

import com.pos.dto.DetalleDevolucionDTO;
import java.util.List;

/**
 * DAO de DetalleDevolución.
 */
public interface DetalleDevolucionDAO {

    List<DetalleDevolucionDTO> findByDevolucionId(Integer devolucionId);

    Integer insert(DetalleDevolucionDTO d);
}