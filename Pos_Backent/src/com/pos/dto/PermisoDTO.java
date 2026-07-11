package com.pos.dto;

/**
 * DTO de Permiso (Spatie Permission).
 */
public class PermisoDTO {

    private Integer id;
    private String name;
    private String guardName;

    public PermisoDTO() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGuardName() { return guardName; }
    public void setGuardName(String guardName) { this.guardName = guardName; }
}