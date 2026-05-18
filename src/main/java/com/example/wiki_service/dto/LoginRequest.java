package com.example.wiki_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @Schema(description = "อีเมล", example = "alice@example.com")
    @NotBlank(message = "email ห้ามว่าง")
    @Email(message = "email ไม่ถูกต้อง")
    private String email;

    @Schema(description = "รหัสผ่าน", example = "P@ssw0rd!")
    @NotBlank(message = "password ห้ามว่าง")
    private String password;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
