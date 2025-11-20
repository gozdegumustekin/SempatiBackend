package com.example.sempati.controller;

import com.example.sempati.dto.UserResponseDTO;
import com.example.sempati.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * NOT: Bu controller artık kullanılmıyor.
 * Auth işlemleri için AuthController kullanın.
 * Bu controller sadece user management işlemleri için kalacak.
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
@Tag(name = "Users (Admin)", description = "Kullanıcı yönetimi işlemleri - Admin")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Tüm kullanıcıları listele", description = "Sistemdeki tüm kullanıcıları getirir (Admin)")
    public List<UserResponseDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Kullanıcı detayı", description = "ID'ye göre kullanıcı bilgilerini getirir")
    public UserResponseDTO getUserById(@PathVariable Long id) {
        return UserResponseDTO.fromUser(userService.findById(id));
    }

    // Register ve Login metodları kaldırıldı - AuthController kullanın!
}