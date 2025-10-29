package com.example.sempati.service.impl;

import com.example.sempati.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendVerificationEmail(String to, String verificationCode) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("SemPati - Email Doğrulama Kodu");

            String htmlContent = buildVerificationEmailHtml(verificationCode);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Doğrulama emaili gönderildi: {}", to);
        } catch (MessagingException e) {
            log.error("Email gönderme hatası: {}", e.getMessage());
            throw new RuntimeException("Email gönderilemedi: " + e.getMessage());
        }
    }

    @Override
    public void sendWelcomeEmail(String to, String name) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("SemPati'ye Hoş Geldiniz!");

            String htmlContent = buildWelcomeEmailHtml(name);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Hoşgeldin emaili gönderildi: {}", to);
        } catch (MessagingException e) {
            log.error("Email gönderme hatası: {}", e.getMessage());
            // Hoşgeldin emaili kritik değil, hata fırlatmıyoruz
        }
    }

    private String buildVerificationEmailHtml(String verificationCode) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            line-height: 1.6;
                            color: #333;
                            max-width: 600px;
                            margin: 0 auto;
                            padding: 20px;
                        }
                        .container {
                            background-color: #f9f9f9;
                            border-radius: 10px;
                            padding: 30px;
                            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
                        }
                        .header {
                            text-align: center;
                            margin-bottom: 30px;
                        }
                        .logo {
                            font-size: 32px;
                            font-weight: bold;
                            color: #4CAF50;
                        }
                        .code-box {
                            background-color: #fff;
                            border: 2px dashed #4CAF50;
                            border-radius: 8px;
                            padding: 20px;
                            text-align: center;
                            margin: 30px 0;
                        }
                        .code {
                            font-size: 36px;
                            font-weight: bold;
                            color: #4CAF50;
                            letter-spacing: 8px;
                        }
                        .footer {
                            text-align: center;
                            margin-top: 30px;
                            font-size: 12px;
                            color: #777;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <div class="logo">🐾 SemPati</div>
                            <h2>Email Doğrulama</h2>
                        </div>

                        <p>Merhaba,</p>

                        <p>SemPati hesabınızı aktive etmek için aşağıdaki 6 haneli doğrulama kodunu kullanın:</p>

                        <div class="code-box">
                            <div class="code">%s</div>
                        </div>

                        <p><strong>Bu kod 15 dakika süreyle geçerlidir.</strong></p>

                        <p>Eğer bu hesabı siz oluşturmadıysanız, bu emaili görmezden gelebilirsiniz.</p>

                        <div class="footer">
                            <p>© 2025 SemPati - Tüm hakları saklıdır.</p>
                            <p>Bu otomatik bir emaildir, lütfen yanıtlamayın.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(verificationCode);
    }

    private String buildWelcomeEmailHtml(String name) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            line-height: 1.6;
                            color: #333;
                            max-width: 600px;
                            margin: 0 auto;
                            padding: 20px;
                        }
                        .container {
                            background-color: #f9f9f9;
                            border-radius: 10px;
                            padding: 30px;
                            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
                        }
                        .header {
                            text-align: center;
                            margin-bottom: 30px;
                        }
                        .logo {
                            font-size: 32px;
                            font-weight: bold;
                            color: #4CAF50;
                        }
                        .welcome {
                            background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
                            color: white;
                            padding: 30px;
                            border-radius: 8px;
                            text-align: center;
                            margin: 20px 0;
                        }
                        .footer {
                            text-align: center;
                            margin-top: 30px;
                            font-size: 12px;
                            color: #777;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <div class="logo">🐾 SemPati</div>
                        </div>

                        <div class="welcome">
                            <h1>Hoş Geldiniz!</h1>
                            <p style="font-size: 18px;">Merhaba %s,</p>
                        </div>

                        <p>SemPati ailesine katıldığınız için teşekkür ederiz! 🎉</p>

                        <p>Email adresiniz başarıyla doğrulandı ve hesabınız aktif durumda.</p>

                        <p>Artık tüm özelliklerimizden yararlanabilirsiniz:</p>
                        <ul>
                            <li>🐕 Pet profilinizi oluşturun</li>
                            <li>📸 Fotoğraflarını paylaşın</li>
                            <li>🏥 Sağlık kayıtlarını takip edin</li>
                            <li>🎯 Ve daha fazlası...</li>
                        </ul>

                        <p>İyi eğlenceler!</p>

                        <div class="footer">
                            <p>© 2025 SemPati - Tüm hakları saklıdır.</p>
                            <p>Sorularınız için: info@sempati.com</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(name);
    }
}