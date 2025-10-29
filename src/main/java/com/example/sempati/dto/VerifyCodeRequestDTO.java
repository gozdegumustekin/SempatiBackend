package com.example.sempati.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerifyCodeRequestDTO {

    @Email(message = "Geçerli bir email adresi giriniz")
    @NotBlank(message = "Email boş olamaz")
    private String email;

    @NotBlank(message = "Doğrulama kodu boş olamaz")
    @Pattern(regexp = "^[0-9]{6}$", message = "Doğrulama kodu 6 haneli olmalıdır")
    private String verificationCode;
}