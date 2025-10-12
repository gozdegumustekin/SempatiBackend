package com.example.sempati.service.impl;

import com.example.sempati.dto.UserResponseDTO;
import com.example.sempati.enums.StatusCodeEnum;
import com.example.sempati.exception.BaseException;
import com.example.sempati.exception.ErrorMessage;
import com.example.sempati.jwt.JwtService;
import com.example.sempati.model.User;
import com.example.sempati.service.AuthService;
import com.example.sempati.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public AuthServiceImpl(UserService userService, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Override
    public Map<String, Object> login(String email, String password) {
        // Authentication
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );

        User user = (User) authentication.getPrincipal();

        // Token oluştur
        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        Map<String, Object> response = new HashMap<>();
        response.put("user", UserResponseDTO.fromUser(user));
        response.put("accessToken", accessToken);
        response.put("refreshToken", refreshToken);
        response.put("tokenType", "Bearer");

        return response;
    }

    @Override
    public Map<String, Object> refreshToken(String refreshToken) {
        if (!jwtService.isTokenValid(refreshToken)) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.UNAUTHORIZED_ERROR, "Geçersiz refresh token"));
        }

        String email = jwtService.getUsername(refreshToken);
        User user = userService.findByEmail(email);

        String newAccessToken = jwtService.generateToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);

        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", newAccessToken);
        response.put("refreshToken", newRefreshToken);
        response.put("tokenType", "Bearer");

        return response;
    }

    @Override
    public void logout(String token) {
        // JWT stateless olduğu için client-side'da token silinir
        // Eğer token blacklist istiyorsanız Redis kullanabilirsiniz
        // Bu örnekte basit bir logout mesajı döndürüyoruz
    }
}
