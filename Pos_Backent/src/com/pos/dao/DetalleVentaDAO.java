package com.pos.dao;

import com.pos.dto.DetalleVentaDTO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO de DetalleVenta.
 */
public interface DetalleVentaDAO {

    List<DetalleVentaDTO> findByVentaId(Integer ventaId);

    DetalleVentaDTO findByVentaYProducto(Integer ventaId, Integer productoId);

    Integer insert(DetalleVentaDTO d);

    boolean deleteByVentaId(Integer ventaId);

    /**
     * Suma la cantidad ya devuelta para un producto en una venta específica.
     */
    java.math.BigDecimal cantidadDevuelta(Integer ventaId, Integer productoId);

    // Reportes
    List<Object[]> productosMasVendidos(LocalDateTime desde, LocalDateTime hasta, int limite);

    List<Object[]> ventasPorProducto(LocalDateTime desde, LocalDateTime hasta);
}