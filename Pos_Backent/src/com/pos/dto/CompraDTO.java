package com.pos.dto;

import com.pos.enums.EstadoCompra;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de Compra (cabecera).
 */
public class CompraDTO {

    private Integer id;
    private Integer proveedorId;
    private Integer userId;
    private LocalDateTime fecha;
    private BigDecimal total;
    private EstadoCompra estado;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Relaciones
    private ProveedorDTO proveedor;
    private UsuarioDTO usuario;
    private List<DetalleCompraDTO> detalles;

    public CompraDTO() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getProveedorId() { return proveedorId; }
    public void setProveedorId(Integer proveedorId) { this.proveedorId = proveedorId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public EstadoCompra getEstado() { return estado; }
    public void setEstado(EstadoCompra estado) { this.estado = estado; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public ProveedorDTO getProveedor() { return proveedor; }
    public void setProveedor(ProveedorDTO proveedor) { this.proveedor = proveedor; }

    public UsuarioDTO getUsuario() { return usuario; }
    public void setUsuario(UsuarioDTO usuario) { this.usuario = usuario; }

    public List<DetalleCompraDTO> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleCompraDTO> detalles) { this.detalles = detalles; }

    public String getTotalFormateado() {
        return com.pos.util.FormatoUtil.moneda(total);
    }
}