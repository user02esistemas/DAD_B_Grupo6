package com.pos.dao;

import com.pos.dto.TipoProveedorDTO;
import java.util.List;

/**
 * DAO de TipoProveedor.
 */
public interface TipoProveedorDAO {

    List<TipoProveedorDTO> findAll();
}