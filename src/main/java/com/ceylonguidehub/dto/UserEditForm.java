package com.ceylonguidehub.dto;

import com.ceylonguidehub.entity.Role;
import jakarta.validation.constraints.*;

public class UserEditForm {
    @NotBlank @Size(max = 100)
    private String fullName;
    @NotNull
    private Role role;
    private boolean enabled = true;
    @Size(max = 72)
    private String newPassword;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
