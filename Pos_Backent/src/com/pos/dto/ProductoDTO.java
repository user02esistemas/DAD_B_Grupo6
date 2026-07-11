package com.pos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de Producto.
 */
public class ProductoDTO {

    private Integer id;
    private String nombre;
    private String codigoBarras;
    private String descripcion;
    private BigDecimal precio;
    private BigDecimal precioCompra;
    private BigDecimal stock;
    private Boolean estado;
    private Integer categoriaId;
    private Integer unidadMedidaId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Objetos relacionados (no persistidos directamente)
    private CategoriaDTO categoria;
    private UnidadMedidaDTO unidadMedida;

    public ProductoDTO() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public BigDecimal getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(BigDecimal precioCompra) { this.precioCompra = precioCompra; }

    public BigDecimal getStock() { return stock; }
    public void setStock(BigDecimal stock) { this.stock = stock; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }

    public Integer getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Integer categoriaId) { this.categoriaId = categoriaId; }

    public Integer getUnidadMedidaId() { return unidadMedidaId; }
    public void setUnidadMedidaId(Integer unidadMedidaId) { this.unidadMedidaId = unidadMedidaId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public CategoriaDTO getCategoria() { return categoria; }
    public void setCategoria(CategoriaDTO categoria) { this.categoria = categoria; }

    public UnidadMedidaDTO getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(UnidadMedidaDTO unidadMedida) { this.unidadMedida = unidadMedida; }

    public boolean tieneStock(BigDecimal cantidad) {
        if (stock == null || cantidad == null) return false;
        return stock.compareTo(cantidad) >= 0;
    }

    public boolean permiteDecimales() {
        return unidadMedida != null && Boolean.TRUE.equals(unidadMedida.getPermiteDecimales());
    }

    public String getPrecioFormateado() {
        return com.pos.util.FormatoUtil.moneda(precio);
    }
}