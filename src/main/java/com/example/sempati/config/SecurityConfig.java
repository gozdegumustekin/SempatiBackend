package com.example.sempati.config;

import com.example.sempati.jwt.AuthEntryPoint;
import com.example.sempati.jwt.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        public static final String AUTHENTICATE = "/api/auth/login";
        public static final String REGISTER = "/api/auth/register";
        public static final String REFRESH_TOKEN = "/api/auth/refresh";
        public static final String LOGOUT = "/api/auth/logout";

        // Email verification endpoints
        public static final String SEND_VERIFICATION_CODE = "/api/verification/send-code";
        public static final String VERIFY_CODE = "/api/verification/verify-code";
        public static final String CHECK_VERIFICATION_STATUS = "/api/verification/check-status/**";

        public static final String[] SWAGGER_PATHS = {
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/swagger-ui.html",
                        "/swagger-ui/index.html",
                        "/api-docs",
                        "/api-docs/**",
                        "/swagger-resources/**",
                        "/webjars/**"
        };

        @Autowired
        private AuthenticationProvider authenticationProvider;

        @Autowired
        private JwtAuthenticationFilter jwtAuthenticationFilter;

        @Autowired
        private AuthEntryPoint authEntryPoint;

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                // CSRF'yi yeni stilde devre dışı
                                .csrf(csrf -> csrf.disable())

                                // Yetkilendirme yapılandırması
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers(
                                                                AUTHENTICATE,
                                                                REGISTER,
                                                                REFRESH_TOKEN,
                                                                LOGOUT,
                                                                SEND_VERIFICATION_CODE,
                                                                VERIFY_CODE,
                                                                CHECK_VERIFICATION_STATUS)
                                                .permitAll()
                                                .requestMatchers(SWAGGER_PATHS).permitAll()
                                                .anyRequest().authenticated())

                                // Exception handling lambda tarzında yazılıyor
                                .exceptionHandling(ex -> ex
                                                .authenticationEntryPoint(authEntryPoint))

                                // Session yönetimi
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                                // Authentication provider ve JWT filtre ekleme
                                .authenticationProvider(authenticationProvider)
                                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

}