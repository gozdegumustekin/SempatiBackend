package com.example.sempati.repository;

import com.example.sempati.model.EmailVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {

    /**
     * Email'e göre en son gönderilen doğrulama kodunu bulur
     */
    Optional<EmailVerification> findTopByEmailOrderByCreatedAtDesc(String email);

    /**
     * Email ve kod ile doğrulama kaydını bulur
     */
    Optional<EmailVerification> findByEmailAndVerificationCode(String email, String verificationCode);

    /**
     * Belirli bir tarihten önce oluşturulmuş kayıtları bulur (temizlik için)
     */
    List<EmailVerification> findByCreatedAtBefore(LocalDateTime dateTime);

    /**
     * Email'e ait tüm doğrulama kayıtlarını bulur
     */
    List<EmailVerification> findByEmail(String email);

    /**
     * Email'e ait doğrulanmamış ve süresi geçmemiş kayıt var mı kontrol eder
     */
    @Query("SELECT CASE WHEN COUNT(ev) > 0 THEN true ELSE false END " +
            "FROM EmailVerification ev " +
            "WHERE ev.email = :email " +
            "AND ev.verified = false " +
            "AND ev.expiresAt > :currentTime")
    boolean hasValidPendingVerification(@Param("email") String email,
            @Param("currentTime") LocalDateTime currentTime);
}