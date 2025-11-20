package com.example.sempati.service;

import com.example.sempati.dto.UserRegisterRequestDTO;
import com.example.sempati.dto.UserResponseDTO;
import com.example.sempati.model.User;

import java.util.List;

public interface UserService {

    /**
     * Yeni kullanıcı kaydı oluşturur (DTO ile)
     * NOT: Bu metod artık AuthService tarafından kullanılıyor
     *
     * @param request Kayıt DTO'su
     * @return Kayıt olan kullanıcının DTO'su
     */
    UserResponseDTO registerUser(UserRegisterRequestDTO request);

    /**
     * Email ve şifre ile kullanıcı girişi yapar
     * NOT: Bu metod artık AuthService tarafından kullanılıyor
     *
     * @param email    Kullanıcı email'i
     * @param password Kullanıcı şifresi
     * @return Giriş yapan kullanıcı entity'si
     */
    User loginUser(String email, String password);

    /**
     * Email ile kullanıcı bulur
     *
     * @param email Kullanıcı email'i
     * @return Bulunan kullanıcı
     */
    User findByEmail(String email);

    /**
     * ID ile kullanıcı bulur
     *
     * @param id Kullanıcı ID'si
     * @return Bulunan kullanıcı
     */
    User findById(Long id);

    /**
     * Tüm kullanıcıları getirir
     *
     * @return Tüm kullanıcıların DTO listesi
     */
    List<UserResponseDTO> getAllUsers();

    /**
     * Kullanıcı bilgilerini günceller
     *
     * @param id   Güncellenecek kullanıcı ID'si
     * @param user Yeni kullanıcı bilgileri
     * @return Güncellenen kullanıcının DTO'su
     */
    UserResponseDTO updateUser(Long id, User user);

    /**
     * Kullanıcıyı siler
     *
     * @param id Silinecek kullanıcı ID'si
     */
    void deleteUser(Long id);
}