package com.example.sempati.service.impl;

import com.example.sempati.dto.UserRegisterRequestDTO;
import com.example.sempati.dto.UserResponseDTO;
import com.example.sempati.enums.StatusCodeEnum;
import com.example.sempati.exception.BaseException;
import com.example.sempati.exception.ErrorMessage;
import com.example.sempati.exception.UserAlreadyExistsException;
import com.example.sempati.jwt.JwtService;
import com.example.sempati.model.User;
import com.example.sempati.repository.UserRepository;
import com.example.sempati.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthServiceImpl(UserRepository userRepository,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponseDTO register(UserRegisterRequestDTO request) {
        // Email kontrolü
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("Bu mail adresine sahip bir kullanıcı zaten var.");
        }

        // Telefon kontrolü
        if (userRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new UserAlreadyExistsException("Bu telefon numarasına sahip bir kullanıcı zaten var.");
        }

        // DTO'dan User entity'sine dönüşüm
        User user = new User();
        user.setName(request.getName());
        user.setSurname(request.getSurname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Kaydet
        User savedUser = userRepository.save(user);

        // Response DTO'ya dönüştür
        return UserResponseDTO.fromUser(savedUser);
    }

    @Override
    public Map<String, Object> login(String email, String password) {
        // Authentication
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password));

        User user = (User) authentication.getPrincipal();

        // Token oluştur
        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        // Response hazırla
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
        User user = userRepository.findByEmail(email)
                .orElseThrow(
                        () -> new BaseException(new ErrorMessage(StatusCodeEnum.NOT_FOUND, "Kullanıcı bulunamadı")));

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
        // İleride Redis ile blacklist eklenebilir
    }
}