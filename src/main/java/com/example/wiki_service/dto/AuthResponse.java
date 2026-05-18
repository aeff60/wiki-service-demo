package com.example.wiki_service.dto;

import com.example.wiki_service.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;

public class AuthResponse {

    @Schema(description = "id ของ user")
    private Long id;

    @Schema(description = "อีเมล", example = "alice@example.com")
    private String email;

    @Schema(description = "ชื่อที่แสดงในระบบ", example = "Alice")
    private String displayName;

    @Schema(description = "role ของ user", example = "VIEWER")
    private Role role;

    @Schema(description = "ข้อความผลลัพธ์", example = "ลงทะเบียนสำเร็จ")
    private String message;

    public AuthResponse(Long id, String email, String displayName, Role role, String message) {
        this.id = id;
        this.email = email;
        this.displayName = displayName;
        this.role = role;
        this.message = message;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public Role getRole() { return role; }
    public String getMessage() { return message; }
}
