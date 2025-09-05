package dev.ruslan.test.dto;

import java.util.UUID;

public class RoleResponse {

    private UUID id;
    private String roleName;

    public RoleResponse() {}

    public RoleResponse(UUID id, String roleName) {
        this.id = id;
        this.roleName = roleName;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    @Override
    public String toString() {
        return "RoleResponse{" +
                "id=" + id +
                ", roleName='" + roleName + '\'' +
                '}';
    }
}