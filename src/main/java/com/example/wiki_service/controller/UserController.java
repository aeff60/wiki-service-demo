package com.example.wiki_service.controller;

import com.example.wiki_service.dto.AuthResponse;
import com.example.wiki_service.dto.LoginRequest;
import com.example.wiki_service.dto.RegisterRequest;
import com.example.wiki_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "ลงทะเบียนและเข้าสู่ระบบ")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "ลงทะเบียนผู้ใช้ใหม่")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "ลงทะเบียนสำเร็จ"),
        @ApiResponse(responseCode = "400", description = "ข้อมูลไม่ถูกต้อง"),
        @ApiResponse(responseCode = "409", description = "อีเมลนี้ถูกใช้งานแล้ว")
    })
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "เข้าสู่ระบบ")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "เข้าสู่ระบบสำเร็จ"),
        @ApiResponse(responseCode = "400", description = "ข้อมูลไม่ถูกต้อง"),
        @ApiResponse(responseCode = "401", description = "อีเมลหรือรหัสผ่านไม่ถูกต้อง")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }
}

