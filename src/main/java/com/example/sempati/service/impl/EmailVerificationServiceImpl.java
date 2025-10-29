package com.example.sempati.service.impl;

import com.example.sempati.enums.StatusCodeEnum;
import com.example.sempati.exception.BaseException;
import com.example.sempati.exception.ErrorMessage;
import com.example.sempati.model.EmailVerification;
import com.example.sempati.model.User;
import com.example.sempati.repository.EmailVerificationRepository;
import com.example.sempati.repository.UserRepository;
import com.example.sempati.service.EmailService;
import com.example.sempati.service.EmailVerificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@Slf4j
public class EmailVerificationServiceImpl implements EmailVerificationService {

    @Autowired
    private EmailVerificationRepository emailVerificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    private static final SecureRandom random = new SecureRandom();

    @Override
    public String sendVerificationCode(String email) {
        // Kullanıcı var mı kontrol et
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new BaseException(
                    new ErrorMessage(StatusCodeEnum.NOT_FOUND, "Bu email adresi ile kayıtlı kullanıcı bulunamadı."));
        }

        User user = userOpt.get();

        // Eğer kullanıcı zaten doğrulanmışsa
        if (user.isEmailVerified()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.BAD_REQUEST, "Email adresi zaten doğrulanmış."));
        }

        // Son 5 dakika içinde kod gönderilmiş mi kontrol et (spam önleme)
        Optional<EmailVerification> recentVerification = emailVerificationRepository
                .findTopByEmailOrderByCreatedAtDesc(email);

        if (recentVerification.isPresent() &&
                recentVerification.get().getCreatedAt().isAfter(LocalDateTime.now().minusMinutes(5))) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.BAD_REQUEST,
                    "Lütfen 5 dakika bekleyip tekrar deneyin."));
        }

        // 6 haneli rastgele kod oluştur
        String verificationCode = generateVerificationCode();

        // Veritabanına kaydet
        EmailVerification emailVerification = new EmailVerification();
        emailVerification.setEmail(email);
        emailVerification.setVerificationCode(verificationCode);
        emailVerificationRepository.save(emailVerification);

        // Email gönder
        try {
            emailService.sendVerificationEmail(email, verificationCode);
            log.info("Doğrulama kodu gönderildi: {}", email);
            return "Doğrulama kodu email adresinize gönderildi. Lütfen email kutunuzu kontrol edin.";
        } catch (Exception e) {
            log.error("Email gönderme hatası: {}", e.getMessage());
            throw new BaseException(new ErrorMessage(StatusCodeEnum.INTERNAL_SERVER,
                    "Email gönderilemedi. Lütfen daha sonra tekrar deneyin."));
        }
    }

    @Override
    public String verifyCode(String email, String verificationCode) {
        // Kullanıcıyı bul
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.NOT_FOUND, "Kullanıcı bulunamadı."));
        }

        User user = userOpt.get();

        // Zaten doğrulanmış mı kontrol et
        if (user.isEmailVerified()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.BAD_REQUEST, "Email adresi zaten doğrulanmış."));
        }

        // Doğrulama kaydını bul
        Optional<EmailVerification> verificationOpt = emailVerificationRepository
                .findByEmailAndVerificationCode(email, verificationCode);

        if (verificationOpt.isEmpty()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.BAD_REQUEST, "Geçersiz doğrulama kodu."));
        }

        EmailVerification verification = verificationOpt.get();

        // Zaten doğrulanmış mı kontrol et
        if (verification.isVerified()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.BAD_REQUEST, "Bu kod zaten kullanılmış."));
        }

        // Süresi dolmuş mu kontrol et
        if (verification.isExpired()) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.BAD_REQUEST,
                    "Doğrulama kodunun süresi dolmuş. Lütfen yeni bir kod isteyin."));
        }

        // Doğrulama başarılı
        verification.setVerified(true);
        verification.setVerifiedAt(LocalDateTime.now());
        emailVerificationRepository.save(verification);

        // Kullanıcıyı aktive et
        user.setEmailVerified(true);
        user.setEnabled(true);
        userRepository.save(user);

        // Hoşgeldin emaili gönder
        try {
            emailService.sendWelcomeEmail(email, user.getName());
        } catch (Exception e) {
            log.warn("Hoşgeldin emaili gönderilemedi: {}", e.getMessage());
            // Kritik değil, devam et
        }

        log.info("Email doğrulandı ve hesap aktive edildi: {}", email);
        return "Email adresiniz başarıyla doğrulandı! Artık hesabınızı kullanabilirsiniz.";
    }

    @Override
    public boolean isEmailVerified(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        return userOpt.isPresent() && userOpt.get().isEmailVerified();
    }

    @Override
    @Scheduled(cron = "0 0 2 * * ?") // Her gün saat 02:00'da çalışır
    public void cleanupExpiredVerifications() {
        log.info("Süresi dolmuş doğrulama kodları temizleniyor...");

        // 30 günden eski kayıtları sil
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<EmailVerification> expiredVerifications = emailVerificationRepository
                .findByCreatedAtBefore(thirtyDaysAgo);

        if (!expiredVerifications.isEmpty()) {
            emailVerificationRepository.deleteAll(expiredVerifications);
            log.info("{} adet süresi dolmuş kayıt silindi.", expiredVerifications.size());
        } else {
            log.info("Silinecek kayıt bulunamadı.");
        }
    }

    /**
     * 6 haneli rastgele doğrulama kodu oluşturur
     */
    private String generateVerificationCode() {
        int code = 100000 + random.nextInt(900000); // 100000-999999 arası
        return String.valueOf(code);
    }
}