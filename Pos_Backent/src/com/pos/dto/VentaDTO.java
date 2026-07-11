package com.pos.dto;

import com.pos.enums.EstadoVenta;
import com.pos.enums.MetodoPago;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de Venta (cabecera).
 */
public class VentaDTO {

    private Integer id;
    private Integer userId;
    private Integer clienteId;
    private LocalDateTime fecha;
    private MetodoPago metodoPago;
    private BigDecimal total;
    private EstadoVenta estado;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Relaciones
    private UsuarioDTO vendedor;
    private ClienteDTO cliente;
    private List<DetalleVentaDTO> detalles;
    private List<DevolucionDTO> devoluciones;

    public VentaDTO() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MetodoPago metodoPago) { this.metodoPago = metodoPago; }

    public String getMetodoPagoString() {
        return metodoPago == null ? null : metodoPago.getValor();
    }

    public void setMetodoPagoString(String s) {
        this.metodoPago = (s == null || s.isEmpty()) ? null : MetodoPago.fromString(s);
    }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public EstadoVenta getEstado() { return estado; }
    public void setEstado(EstadoVenta estado) { this.estado = estado; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public UsuarioDTO getVendedor() { return vendedor; }
    public void setVendedor(UsuarioDTO vendedor) { this.vendedor = vendedor; }

    public ClienteDTO getCliente() { return cliente; }
    public void setCliente(ClienteDTO cliente) { this.cliente = cliente; }

    public List<DetalleVentaDTO> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVentaDTO> detalles) { this.detalles = detalles; }

    public List<DevolucionDTO> getDevoluciones() { return devoluciones; }
    public void setDevoluciones(List<DevolucionDTO> devoluciones) { this.devoluciones = devoluciones; }

    public String getTotalFormateado() {
        return com.pos.util.FormatoUtil.moneda(total);
    }
}