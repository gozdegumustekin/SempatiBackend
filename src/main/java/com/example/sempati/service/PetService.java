package com.example.sempati.service;

import com.example.sempati.dto.PetResponseDTO;
import com.example.sempati.model.Pet;

import java.util.List;

public interface PetService {

    /**
     * Tüm petleri getirir
     *
     * @return Tüm petlerin DTO listesi
     */
    List<PetResponseDTO> getAllPets();

    /**
     * ID'ye göre pet getirir
     *
     * @param id Pet ID'si
     * @return Bulunan pet'in DTO'su
     */
    PetResponseDTO getPetById(Long id);

    /**
     * Kullanıcının petlerini getirir
     *
     * @param ownerId Pet sahibi ID'si
     * @return Kullanıcının petlerinin DTO listesi
     */
    List<PetResponseDTO> getPetsByOwner(Long ownerId);

    /**
     * Yeni pet oluşturur
     *
     * @param pet     Oluşturulacak pet bilgileri
     * @param ownerId Pet sahibi ID'si
     * @return Oluşturulan pet'in DTO'su
     */
    PetResponseDTO createPet(Pet pet, Long ownerId);

    /**
     * Pet'i tamamen günceller
     *
     * @param id         Güncellenecek pet ID'si
     * @param updatedPet Yeni pet bilgileri
     * @param ownerId    Pet sahibi ID'si
     * @return Güncellenen pet'in DTO'su
     */
    PetResponseDTO updatePet(Long id, Pet updatedPet, Long ownerId);

    /**
     * Pet'in belirli alanlarını günceller
     *
     * @param id         Güncellenecek pet ID'si
     * @param petUpdates Güncellenecek alanlar
     * @param ownerId    Pet sahibi ID'si
     * @return Güncellenen pet'in DTO'su
     */
    PetResponseDTO patchPet(Long id, Pet petUpdates, Long ownerId);

    /**
     * Pet'i siler
     *
     * @param id      Silinecek pet ID'si
     * @param ownerId Pet sahibi ID'si
     */
    void deletePet(Long id, Long ownerId);

    /**
     * Tür'e göre petleri getirir
     *
     * @param species Pet türü
     * @return Belirtilen türdeki petlerin DTO listesi
     */
    List<PetResponseDTO> getPetsBySpecies(Pet.PetSpecies species);

    /**
     * İsim ile pet arar
     *
     * @param name Aranacak pet ismi
     * @return Bulunan petlerin DTO listesi
     */
    List<PetResponseDTO> searchPetsByName(String name);
}
