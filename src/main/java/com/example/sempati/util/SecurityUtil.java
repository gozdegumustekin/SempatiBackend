package com.example.sempati.util;

import com.example.sempati.enums.StatusCodeEnum;
import com.example.sempati.exception.BaseException;
import com.example.sempati.exception.ErrorMessage;
import com.example.sempati.model.User;
import com.example.sempati.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtil {

    private final UserRepository userRepository;

    public SecurityUtil(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BaseException(new ErrorMessage(
                    StatusCodeEnum.NOT_FOUND,
                    "Kullanıcı oturumu bulunamadı."
            ));
        }

        String username = authentication.getName();

        return userRepository.findByEmail(username)
                .orElseThrow(() -> new BaseException(
                        new ErrorMessage(StatusCodeEnum.NOT_FOUND, "User not found")
                ));
    }
}