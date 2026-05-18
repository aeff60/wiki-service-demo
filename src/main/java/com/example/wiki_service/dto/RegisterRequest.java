package com.example.wiki_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @Schema(description = "อีเมล", example = "alice@example.com")
    @NotBlank(message = "email ห้ามว่าง")
    @Email(message = "email ไม่ถูกต้อง")
    private String email;

    @Schema(description = "ชื่อที่แสดงในระบบ", example = "Alice")
    @NotBlank(message = "displayName ห้ามว่าง")
    @Size(min = 2, max = 50, message = "displayName ต้องมี 2-50 ตัวอักษร")
    private String displayName;

    @Schema(description = "รหัสผ่าน (อย่างน้อย 8 ตัวอักษร)", example = "P@ssw0rd!")
    @NotBlank(message = "password ห้ามว่าง")
    @Size(min = 8, message = "password ต้องมีอย่างน้อย 8 ตัวอักษร")
    private String password;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
