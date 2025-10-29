package com.example.sempati.service;

public interface EmailVerificationService {

    /**
     * Email adresine 6 haneli doğrulama kodu gönderir
     *
     * @param email Doğrulama kodu gönderilecek email adresi
     * @return Başarı mesajı
     */
    String sendVerificationCode(String email);

    /**
     * Email ve doğrulama kodunu kontrol eder ve hesabı aktive eder
     *
     * @param email            Email adresi
     * @param verificationCode 6 haneli doğrulama kodu
     * @return Başarı mesajı
     */
    String verifyCode(String email, String verificationCode);

    /**
     * Email adresinin doğrulanıp doğrulanmadığını kontrol eder
     *
     * @param email Email adresi
     * @return Doğrulandıysa true
     */
    boolean isEmailVerified(String email);

    /**
     * Süresi dolmuş doğrulama kodlarını temizler (scheduled task için)
     */
    void cleanupExpiredVerifications();
}