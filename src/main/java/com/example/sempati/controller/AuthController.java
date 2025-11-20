package com.example.sempati.controller;

import com.example.sempati.dto.*;
import com.example.sempati.model.RootEntity;
import com.example.sempati.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@Tag(name = "Authentication", description = "Kullanıcı kimlik doğrulama işlemleri")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Yeni kullanıcı kaydı", description = "Yeni kullanıcı oluşturur. DTO kullanarak güvenli kayıt işlemi yapar.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Kullanıcı başarıyla oluşturuldu"),
            @ApiResponse(responseCode = "400", description = "Geçersiz veri veya email/telefon zaten kullanılıyor")
    })
    public RootEntity<UserResponseDTO> register(@Valid @RequestBody UserRegisterRequestDTO request) {
        UserResponseDTO registeredUser = authService.register(request);
        return RootEntity.success(registeredUser);
    }

    @PostMapping("/login")
    @Operation(summary = "Kullanıcı girişi", description = "Email ve şifre ile giriş yapar. Access token ve refresh token döner.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Giriş başarılı"),
            @ApiResponse(responseCode = "401", description = "Geçersiz email veya şifre")
    })
    public RootEntity<Map<String, Object>> login(@Valid @RequestBody UserLoginRequestDTO request) {
        Map<String, Object> response = authService.login(request.getEmail(), request.getPassword());
        return RootEntity.success(response);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Token yenile", description = "Refresh token kullanarak yeni access token ve refresh token oluşturur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token yenilendi"),
            @ApiResponse(responseCode = "401", description = "Geçersiz refresh token")
    })
    public RootEntity<Map<String, Object>> refreshToken(@Valid @RequestBody RefreshTokenRequestDTO request) {
        Map<String, Object> response = authService.refreshToken(request.getRefreshToken());
        return RootEntity.success(response);
    }

    @PostMapping("/logout")
    @Operation(summary = "Çıkış yap", description = "Kullanıcı oturumunu sonlandırır")
    public RootEntity<String> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null && token.startsWith("Bearer ")) {
            authService.logout(token.substring(7));
        }
        return RootEntity.success("Başarıyla çıkış yapıldı.");
    }
}