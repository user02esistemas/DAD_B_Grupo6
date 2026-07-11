package com.pos.dto;

import java.time.LocalDateTime;

/**
 * DTO de Unidad de Medida.
 */
public class UnidadMedidaDTO {

    private Integer id;
    private String nombre;
    private String abreviatura;
    private Boolean permiteDecimales;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UnidadMedidaDTO() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getAbreviatura() { return abreviatura; }
    public void setAbreviatura(String abreviatura) { this.abreviatura = abreviatura; }

    public Boolean getPermiteDecimales() { return permiteDecimales; }
    public void setPermiteDecimales(Boolean permiteDecimales) { this.permiteDecimales = permiteDecimales; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}