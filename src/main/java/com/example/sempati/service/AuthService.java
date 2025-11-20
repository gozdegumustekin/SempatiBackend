package com.example.sempati.service;

import com.example.sempati.dto.UserRegisterRequestDTO;
import com.example.sempati.dto.UserResponseDTO;

import java.util.Map;

public interface AuthService {

    /**
     * Yeni kullanıcı kaydı oluşturur (DTO ile)
     *
     * @param request Kullanıcı kayıt DTO'su
     * @return Kayıt olan kullanıcının DTO'su
     */
    UserResponseDTO register(UserRegisterRequestDTO request);

    /**
     * Kullanıcı girişi yapar ve token oluşturur
     *
     * @param email    Kullanıcı email'i
     * @param password Kullanıcı şifresi
     * @return Kullanıcı bilgileri ve tokenlar
     */
    Map<String, Object> login(String email, String password);

    /**
     * Refresh token ile yeni access token oluşturur
     *
     * @param refreshToken Mevcut refresh token
     * @return Yeni tokenlar
     */
    Map<String, Object> refreshToken(String refreshToken);

    /**
     * Kullanıcı çıkışı yapar
     *
     * @param token Kullanıcının token'ı
     */
    void logout(String token);
}