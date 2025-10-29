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
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public AuthServiceImpl(UserService userService, JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Override
    public Map<String, Object> login(String email, String password) {
        // Önce kullanıcının email doğrulama durumunu kontrol et
        User user = userService.findByEmail(email);

        if (!user.isEmailVerified()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.FORBIDDEN_ERROR,
                    "Email adresiniz doğrulanmamış. Lütfen email adresinize gönderilen doğrulama kodunu girin."));
        }

        if (!user.isEnabled()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.FORBIDDEN_ERROR,
                    "Hesabınız aktif değil. Lütfen sistem yöneticisi ile iletişime geçin."));
        }

        // Authentication
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password));

            User authenticatedUser = (User) authentication.getPrincipal();

            // Token oluştur
            String accessToken = jwtService.generateToken(authenticatedUser);
            String refreshToken = jwtService.generateRefreshToken(authenticatedUser);

            Map<String, Object> response = new HashMap<>();
            response.put("user", UserResponseDTO.fromUser(authenticatedUser));
            response.put("accessToken", accessToken);
            response.put("refreshToken", refreshToken);
            response.put("tokenType", "Bearer");

            return response;
        } catch (DisabledException e) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.FORBIDDEN_ERROR,
                    "Hesabınız aktif değil."));
        } catch (AuthenticationException e) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.UNAUTHORIZED_ERROR,
                    "Email veya şifre hatalı."));
        }
    }

    @Override
    public Map<String, Object> refreshToken(String refreshToken) {
        if (!jwtService.isTokenValid(refreshToken)) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.UNAUTHORIZED_ERROR, "Geçersiz refresh token"));
        }

        String email = jwtService.getUsername(refreshToken);
        User user = userService.findByEmail(email);

        // Email doğrulama ve aktiflik kontrolü
        if (!user.isEmailVerified() || !user.isEnabled()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.FORBIDDEN_ERROR,
                    "Hesabınız aktif değil."));
        }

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