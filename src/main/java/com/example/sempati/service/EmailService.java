package com.example.sempati.service;

public interface EmailService {

    /**
     * Doğrulama kodu içeren email gönderir
     *
     * @param to               Alıcı email adresi
     * @param verificationCode 6 haneli doğrulama kodu
     */
    void sendVerificationEmail(String to, String verificationCode);

    /**
     * Email doğrulandığında hoşgeldin emaili gönderir
     *
     * @param to   Alıcı email adresi
     * @param name Kullanıcı adı
     */
    void sendWelcomeEmail(String to, String name);
}