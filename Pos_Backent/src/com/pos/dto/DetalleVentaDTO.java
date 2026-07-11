package com.pos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de Detalle de Venta.
 */
public class DetalleVentaDTO {

    private Integer id;
    private Integer ventaId;
    private Integer productoId;
    private BigDecimal cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private ProductoDTO producto;

    // Transient: cantidad ya devuelta (no persistida)
    private transient java.math.BigDecimal cantidadDevuelta = java.math.BigDecimal.ZERO;

    public DetalleVentaDTO() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getVentaId() { return ventaId; }
    public void setVentaId(Integer ventaId) { this.ventaId = ventaId; }

    public Integer getProductoId() { return productoId; }
    public void setProductoId(Integer productoId) { this.productoId = productoId; }

    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public ProductoDTO getProducto() { return producto; }
    public void setProducto(ProductoDTO producto) { this.producto = producto; }

    public java.math.BigDecimal getCantidadDevuelta() { return cantidadDevuelta; }
    public void setCantidadDevuelta(java.math.BigDecimal cantidadDevuelta) { this.cantidadDevuelta = cantidadDevuelta; }

    public BigDecimal calcularSubtotal() {
        if (cantidad == null || precioUnitario == null) return BigDecimal.ZERO;
        return cantidad.multiply(precioUnitario);
    }
}