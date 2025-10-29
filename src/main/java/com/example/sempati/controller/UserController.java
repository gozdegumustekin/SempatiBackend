package com.example.sempati.controller;

import com.example.sempati.dto.UserResponseDTO;
import com.example.sempati.model.User;
import com.example.sempati.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*") // Tüm kaynaklardan gelen istekleri kabul et
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // KAYIT İSTEĞİ
    @PostMapping("/register")
    public UserResponseDTO registerUser(@RequestBody User user) {
        return userService.registerUser(user);
    }

    // GİRİŞ İSTEĞİ
    @PostMapping("/login")
    public User loginUser(@RequestBody LoginRequest loginRequest) {
        return userService.loginUser(loginRequest.getEmail(), loginRequest.getPassword());
    }

    // Giriş için ayrı bir sınıf: sadece mail & password alıyoruz
    public static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() { // farklı class
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
