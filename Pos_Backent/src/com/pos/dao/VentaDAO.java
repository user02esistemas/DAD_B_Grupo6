package com.pos.dao;

import com.pos.dto.VentaDTO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Venta.
 */
public interface VentaDAO {

    Optional<VentaDTO> findById(Integer id);

    List<VentaDTO> findAll(String search, String estado, LocalDateTime fechaDesde, LocalDateTime fechaHasta, int limit, int offset);

    int countAll(String search, String estado, LocalDateTime fechaDesde, LocalDateTime fechaHasta);

    List<VentaDTO> findByFechaRange(LocalDateTime desde, LocalDateTime hasta, String estado);

    Integer insert(VentaDTO v);

    boolean update(VentaDTO v);

    boolean updateEstado(Integer id, String estado);

    boolean delete(Integer id);

    // Resumen dashboard
    BigDecimal totalVentasHoy();

    BigDecimal totalVentasAyer();

    BigDecimal totalComprasHoy();

    BigDecimal totalComprasAyer();

    int countVentasPendientes();

    int countProductosBajoStock(int limite);

    // Para gráficos
    List<Object[]> ventasPorDiaUltimos7Dias();

    List<VentaDTO> ventasPorMetodoPago(LocalDateTime desde, LocalDateTime hasta);
}