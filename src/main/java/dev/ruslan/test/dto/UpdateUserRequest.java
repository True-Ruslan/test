package dev.ruslan.test.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateUserRequest {

    @Size(max = 255, message = "FIO cannot exceed 255 characters")
    private String fio;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    private String phoneNumber;

    @Size(max = 500, message = "Avatar URL cannot exceed 500 characters")
    private String avatar;

    private String roleName;

    public UpdateUserRequest() {
    }

    public UpdateUserRequest(String fio, String phoneNumber, String avatar, String roleName) {
        this.fio = fio;
        this.phoneNumber = phoneNumber;
        this.avatar = avatar;
        this.roleName = roleName;
    }

    public String getFio() {
        return fio;
    }

    public void setFio(String fio) {
        this.fio = fio;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public boolean hasUpdates() {
        return fio != null || phoneNumber != null || avatar != null || roleName != null;
    }

    @Override
    public String toString() {
        return "UpdateUserRequest{" +
                "fio='" + fio + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", avatar='" + avatar + '\'' +
                ", roleName='" + roleName + '\'' +
                '}';
    }
}