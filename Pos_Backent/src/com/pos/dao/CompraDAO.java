package com.pos.dao;

import com.pos.dto.CompraDTO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Compra.
 */
public interface CompraDAO {

    Optional<CompraDTO> findById(Integer id);

    List<CompraDTO> findAll(Integer proveedorId, String estado, LocalDateTime fechaDesde, LocalDateTime fechaHasta, int limit, int offset);

    int countAll(Integer proveedorId, String estado, LocalDateTime fechaDesde, LocalDateTime fechaHasta);

    List<CompraDTO> findByFechaRange(LocalDateTime desde, LocalDateTime hasta);

    Integer insert(CompraDTO c);

    boolean updateEstado(Integer id, String estado);

    boolean delete(Integer id);

    java.math.BigDecimal totalCompras(LocalDateTime desde, LocalDateTime hasta);

    List<Object[]> comprasPorProveedor(LocalDateTime desde, LocalDateTime hasta);

    List<Object[]> comprasPorDia(LocalDateTime desde, LocalDateTime hasta);
}