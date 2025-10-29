package com.example.sempati.service.impl;

import com.example.sempati.dto.UserResponseDTO;
import com.example.sempati.enums.StatusCodeEnum;
import com.example.sempati.exception.*;
import com.example.sempati.model.User;
import com.example.sempati.repository.UserRepository;
import com.example.sempati.service.EmailVerificationService;
import com.example.sempati.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Lazy EmailVerificationService emailVerificationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
    }

    @Override
    public UserResponseDTO registerUser(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("Bu mail adresine sahip bir kullanıcı zaten var.");
        }

        if (userRepository.findByPhone(user.getPhone()).isPresent()) {
            throw new UserAlreadyExistsException("Bu telefon numarasına sahip bir kullanıcı zaten var.");
        }

        // Şifreyi hashle
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Kullanıcıyı kaydet (email doğrulanmamış ve disabled olarak)
        user.setEmailVerified(false);
        user.setEnabled(false);

        User savedUser = userRepository.save(user);

        // Email doğrulama kodu gönder
        try {
            emailVerificationService.sendVerificationCode(user.getEmail());
            log.info("Kullanıcı kaydedildi ve doğrulama kodu gönderildi: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Doğrulama kodu gönderilirken hata oluştu: {}", e.getMessage());
            // Kullanıcı kayıtlı kaldı ama email gönderilemedi
            // Manuel olarak kod isteyebilir
        }

        return UserResponseDTO.fromUser(savedUser);
    }

    @Override
    public User loginUser(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            throw new UserNotFoundException("Mail adresi bulunamadı.");
        }

        User user = userOpt.get();

        if (!user.isEmailVerified()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.FORBIDDEN_ERROR,
                    "Email adresiniz doğrulanmamış."));
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("Şifre yanlış.");
        }

        return user;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı."));
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı."));
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponseDTO::fromUser)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponseDTO updateUser(Long id, User user) {
        User existingUser = findById(id);

        // Email değiştirilirse kontrol et
        if (!existingUser.getEmail().equals(user.getEmail()) &&
                userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.BAD_REQUEST, "Bu mail adresi zaten kullanılıyor."));
        }

        // Phone değiştirilirse kontrol et
        if (!existingUser.getPhone().equals(user.getPhone()) &&
                userRepository.findByPhone(user.getPhone()).isPresent()) {
            throw new BaseException(
                    new ErrorMessage(StatusCodeEnum.BAD_REQUEST, "Bu telefon numarası zaten kullanılıyor."));
        }

        existingUser.setName(user.getName());
        existingUser.setSurname(user.getSurname());

        // Email değiştirilirse yeniden doğrulama gerekir
        if (!existingUser.getEmail().equals(user.getEmail())) {
            existingUser.setEmail(user.getEmail());
            existingUser.setEmailVerified(false);
            existingUser.setEnabled(false);

            try {
                emailVerificationService.sendVerificationCode(user.getEmail());
            } catch (Exception e) {
                log.error("Email değişikliği doğrulama kodu gönderilemedi: {}", e.getMessage());
            }
        }

        existingUser.setPhone(user.getPhone());

        // Şifre değiştirilirse hashle
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        User updatedUser = userRepository.save(existingUser);
        return UserResponseDTO.fromUser(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        User user = findById(id);
        userRepository.delete(user);
    }
}