package com.example.sempati.controller;

import com.example.sempati.dto.*;
import com.example.sempati.model.RootEntity;
import com.example.sempati.service.AuthService;
import com.example.sempati.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@Tag(name = "Authentication", description = "Kullanıcı kimlik doğrulama işlemleri")
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    @Autowired
    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Kullanıcı kaydı", description = "Yeni kullanıcı kaydı oluşturur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Kayıt başarılı"),
            @ApiResponse(responseCode = "400", description = "Geçersiz veri")
    })
    public RootEntity<UserResponseDTO> registerUser(@Valid @RequestBody UserRegisterRequestDTO request) {
        // DTO'dan User entity'sine dönüştür
        com.example.sempati.model.User user = new com.example.sempati.model.User();
        user.setName(request.getName());
        user.setSurname(request.getSurname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(request.getPassword());

        UserResponseDTO response = userService.registerUser(user);
        return RootEntity.success(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Kullanıcı girişi", description = "Email ve şifre ile giriş yapar")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Giriş başarılı"),
            @ApiResponse(responseCode = "401", description = "Geçersiz kimlik bilgileri")
    })
    public RootEntity<Map<String, Object>> loginUser(@Valid @RequestBody UserLoginRequestDTO request) {
        Map<String, Object> loginResponse = authService.login(request.getEmail(), request.getPassword());
        return RootEntity.success(loginResponse);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Token yenileme", description = "Refresh token ile yeni access token oluşturur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token yenilendi"),
            @ApiResponse(responseCode = "401", description = "Geçersiz refresh token")
    })
    public RootEntity<Map<String, Object>> refreshToken(@Valid @RequestBody RefreshTokenRequestDTO request) {
        Map<String, Object> refreshResponse = authService.refreshToken(request.getRefreshToken());
        return RootEntity.success(refreshResponse);
    }

    @PostMapping("/logout")
    @Operation(summary = "Kullanıcı çıkışı", description = "Kullanıcı çıkışı yapar")
    public RootEntity<String> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token.replace("Bearer ", ""));
        return RootEntity.success("Başarıyla çıkış yapıldı.");
    }

    @GetMapping("/users")
    @Operation(summary = "Tüm kullanıcıları listele", description = "Sistemdeki tüm kullanıcıları getirir")
    public RootEntity<List<UserResponseDTO>> getAllUsers() {
        List<UserResponseDTO> users = userService.getAllUsers();
        return RootEntity.success(users);
    }

    @GetMapping("/users/{id}")
    @Operation(summary = "Kullanıcı detayı", description = "ID'ye göre kullanıcı bilgilerini getirir")
    public RootEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        com.example.sempati.model.User user = userService.findById(id);
        return RootEntity.success(UserResponseDTO.fromUser(user));
    }

}
