package com.example.sempati.controller;

import com.example.sempati.dto.SendVerificationCodeRequestDTO;
import com.example.sempati.dto.VerifyCodeRequestDTO;
import com.example.sempati.model.RootEntity;
import com.example.sempati.service.EmailVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verification")
@CrossOrigin(origins = "*")
@Tag(name = "Email Verification", description = "Email doğrulama işlemleri")
public class EmailVerificationController {

    private final EmailVerificationService emailVerificationService;

    @Autowired
    public EmailVerificationController(EmailVerificationService emailVerificationService) {
        this.emailVerificationService = emailVerificationService;
    }

    @PostMapping("/send-code")
    @Operation(summary = "Doğrulama kodu gönder", description = "Belirtilen email adresine 6 haneli doğrulama kodu gönderir. Kod 15 dakika geçerlidir.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Doğrulama kodu gönderildi"),
            @ApiResponse(responseCode = "400", description = "Email zaten doğrulanmış veya çok sık istek"),
            @ApiResponse(responseCode = "404", description = "Kullanıcı bulunamadı")
    })
    public RootEntity<String> sendVerificationCode(
            @Valid @RequestBody SendVerificationCodeRequestDTO request) {
        String message = emailVerificationService.sendVerificationCode(request.getEmail());
        return RootEntity.success(message);
    }

    @PostMapping("/verify-code")
    @Operation(summary = "Doğrulama kodunu kontrol et", description = "Email adresi ve 6 haneli doğrulama kodunu kontrol eder. Doğruysa hesabı aktive eder.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email doğrulandı, hesap aktive edildi"),
            @ApiResponse(responseCode = "400", description = "Geçersiz kod veya süre dolmuş"),
            @ApiResponse(responseCode = "404", description = "Kullanıcı bulunamadı")
    })
    public RootEntity<String> verifyCode(
            @Valid @RequestBody VerifyCodeRequestDTO request) {
        String message = emailVerificationService.verifyCode(
                request.getEmail(),
                request.getVerificationCode());
        return RootEntity.success(message);
    }

    @GetMapping("/check-status/{email}")
    @Operation(summary = "Email doğrulama durumunu kontrol et", description = "Belirtilen email adresinin doğrulanıp doğrulanmadığını kontrol eder")
    public RootEntity<Boolean> checkVerificationStatus(@PathVariable String email) {
        boolean isVerified = emailVerificationService.isEmailVerified(email);
        return RootEntity.success(isVerified);
    }
}