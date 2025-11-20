package com.example.sempati.service.impl;

import com.example.sempati.dto.UserRegisterRequestDTO;
import com.example.sempati.dto.UserResponseDTO;
import com.example.sempati.enums.StatusCodeEnum;
import com.example.sempati.exception.*;
import com.example.sempati.model.User;
import com.example.sempati.repository.UserRepository;
import com.example.sempati.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponseDTO registerUser(UserRegisterRequestDTO request) {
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
    public User loginUser(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            throw new UserNotFoundException("Mail adresi bulunamadı.");
        }

        User user = userOpt.get();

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
        existingUser.setEmail(user.getEmail());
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