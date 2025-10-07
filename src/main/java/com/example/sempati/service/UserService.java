package com.example.sempati.service;

import com.example.sempati.model.User;
import com.example.sempati.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    // Constructor injection (tavsiye edilen yöntem)
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Kullanıcı kaydı
    public User registerUser(User user) {
        // Aynı telefon numarasıyla daha önce kayıt yapılmış mı?
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Bu mail adresine sahip bir kullanıcı var.");
        }

        // (Gelişmiş projelerde burada şifre hashing yapılmalı)
        return userRepository.save(user);
    }

    // Kullanıcı girişi
    public User loginUser(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            throw new RuntimeException("Mail adresi bulunamadı.");
        }

        User user = userOpt.get();

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Şifre yanlış.");
        }

        return user;
    }
}
