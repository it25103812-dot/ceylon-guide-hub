package com.ceylonguidehub.dto;

import com.ceylonguidehub.entity.Role;
import jakarta.validation.constraints.*;

public class RegisterForm {
    @NotBlank @Size(max = 100)
    private String fullName;
    @NotBlank @Email @Size(max = 150)
    private String email;
    @NotBlank @Size(min = 8, max = 72, message = "Password must be 8-72 characters")
    private String password;
    private Role role = Role.TOURIST;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
