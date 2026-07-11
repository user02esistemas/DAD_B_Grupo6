package com.pos.dao;

import com.pos.dto.ConfiguracionDTO;
import java.util.Optional;

/**
 * DAO de Configuración.
 */
public interface ConfiguracionDAO {

    Optional<ConfiguracionDTO> find();

    boolean save(ConfiguracionDTO c);

    boolean update(ConfiguracionDTO c);
}