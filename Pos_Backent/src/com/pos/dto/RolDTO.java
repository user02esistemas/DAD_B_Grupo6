package com.pos.dto;

/**
 * DTO de Rol (Spatie Permission).
 */
public class RolDTO {

    private Integer id;
    private String name;
    private String guardName;
    private Integer usersCount;
    private Integer permissionsCount;

    public RolDTO() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGuardName() { return guardName; }
    public void setGuardName(String guardName) { this.guardName = guardName; }

    public Integer getUsersCount() { return usersCount; }
    public void setUsersCount(Integer usersCount) { this.usersCount = usersCount; }

    public Integer getPermissionsCount() { return permissionsCount; }
    public void setPermissionsCount(Integer permissionsCount) { this.permissionsCount = permissionsCount; }
}