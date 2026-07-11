package com.pos.dao;

import com.pos.dto.PermisoDTO;
import java.util.List;

/**
 * DAO de Permisos.
 */
public interface PermisoDAO {

    List<PermisoDTO> findAll();
}