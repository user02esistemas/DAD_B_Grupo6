package com.pos.dto;

import java.time.LocalDateTime;

/**
 * DTO de Proveedor.
 */
public class ProveedorDTO {

    private Integer id;
    private String nombre;
    private String rucDni;
    private String telefono;
    private String direccion;
    private String correo;
    private String observaciones;
    private Integer tipoProveedorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private TipoProveedorDTO tipoProveedor;

    public ProveedorDTO() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRucDni() { return rucDni; }
    public void setRucDni(String rucDni) { this.rucDni = rucDni; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Integer getTipoProveedorId() { return tipoProveedorId; }
    public void setTipoProveedorId(Integer tipoProveedorId) { this.tipoProveedorId = tipoProveedorId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public TipoProveedorDTO getTipoProveedor() { return tipoProveedor; }
    public void setTipoProveedor(TipoProveedorDTO tipoProveedor) { this.tipoProveedor = tipoProveedor; }
}