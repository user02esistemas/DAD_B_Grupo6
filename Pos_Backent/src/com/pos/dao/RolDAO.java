package com.pos.dao;

import com.pos.dto.RolDTO;
import java.util.List;

/**
 * DAO de Roles.
 */
public interface RolDAO {

    RolDTO findById(Integer id);

    List<RolDTO> findAll();

    List<RolDTO> findAllWithCounts();
}