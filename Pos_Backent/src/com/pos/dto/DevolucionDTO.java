package com.pos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de Devolución.
 */
public class DevolucionDTO {

    private Integer id;
    private Integer ventaId;
    private Integer userId;
    private LocalDateTime fecha;
    private String motivo;
    private BigDecimal totalDevuelto;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private VentaDTO venta;
    private UsuarioDTO usuario;
    private List<DetalleDevolucionDTO> detalles;

    public DevolucionDTO() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getVentaId() { return ventaId; }
    public void setVentaId(Integer ventaId) { this.ventaId = ventaId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public BigDecimal getTotalDevuelto() { return totalDevuelto; }
    public void setTotalDevuelto(BigDecimal totalDevuelto) { this.totalDevuelto = totalDevuelto; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public VentaDTO getVenta() { return venta; }
    public void setVenta(VentaDTO venta) { this.venta = venta; }

    public UsuarioDTO getUsuario() { return usuario; }
    public void setUsuario(UsuarioDTO usuario) { this.usuario = usuario; }

    public List<DetalleDevolucionDTO> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleDevolucionDTO> detalles) { this.detalles = detalles; }

    public String getTotalFormateado() {
        return com.pos.util.FormatoUtil.moneda(totalDevuelto);
    }
}