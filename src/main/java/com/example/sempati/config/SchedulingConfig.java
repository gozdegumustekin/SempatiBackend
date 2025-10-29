package com.example.sempati.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class SchedulingConfig {
    // Scheduled task'leri aktifleştir
    // EmailVerificationServiceImpl'deki @Scheduled metodları çalışacak
}