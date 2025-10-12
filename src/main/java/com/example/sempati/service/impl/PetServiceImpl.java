package com.example.sempati.service.impl;

import com.example.sempati.dto.PetResponseDTO;
import com.example.sempati.enums.StatusCodeEnum;
import com.example.sempati.exception.BaseException;
import com.example.sempati.exception.ErrorMessage;
import com.example.sempati.model.Pet;
import com.example.sempati.model.User;
import com.example.sempati.repository.PetRepository;
import com.example.sempati.service.PetService;
import com.example.sempati.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class PetServiceImpl implements PetService {

    private final PetRepository petRepository;
    private final UserService userService;

    @Autowired
    public PetServiceImpl(PetRepository petRepository, UserService userService) {
        this.petRepository = petRepository;
        this.userService = userService;
    }

    @Override
    public List<PetResponseDTO> getAllPets() {
        return petRepository.findAll().stream()
                .map(PetResponseDTO::fromPet)
                .collect(Collectors.toList());
    }

    @Override
    public PetResponseDTO getPetById(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new BaseException(new ErrorMessage(StatusCodeEnum.NOT_FOUND, "Pet bulunamadı.")));
        return PetResponseDTO.fromPet(pet);
    }

    @Override
    public List<PetResponseDTO> getPetsByOwner(Long ownerId) {
        User owner = userService.findById(ownerId);
        return petRepository.findByOwner(owner).stream()
                .map(PetResponseDTO::fromPet)
                .collect(Collectors.toList());
    }

    @Override
    public PetResponseDTO createPet(Pet pet, Long ownerId) {
        User owner = userService.findById(ownerId);
        pet.setOwner(owner);
        Pet savedPet = petRepository.save(pet);
        return PetResponseDTO.fromPet(savedPet);
    }

    @Override
    public PetResponseDTO updatePet(Long id, Pet updatedPet, Long ownerId) {
        Pet existingPet = getPetEntityById(id);

        // Pet'in sahibi kontrolü
        if (!existingPet.getOwner().getId().equals(ownerId)) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.FORBIDDEN_ERROR, "Bu pet'i güncelleme yetkiniz yok."));
        }

        // Tüm alanları güncelle
        existingPet.setName(updatedPet.getName());
        existingPet.setSpecies(updatedPet.getSpecies());
        existingPet.setBreed(updatedPet.getBreed());
        existingPet.setBirthDate(updatedPet.getBirthDate());
        existingPet.setGender(updatedPet.getGender());
        existingPet.setDescription(updatedPet.getDescription());
        existingPet.setPhotoUrl(updatedPet.getPhotoUrl());

        Pet savedPet = petRepository.save(existingPet);
        return PetResponseDTO.fromPet(savedPet);
    }

    @Override
    public PetResponseDTO patchPet(Long id, Pet petUpdates, Long ownerId) {
        Pet existingPet = getPetEntityById(id);

        // Pet'in sahibi kontrolü
        if (!existingPet.getOwner().getId().equals(ownerId)) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.FORBIDDEN_ERROR, "Bu pet'i güncelleme yetkiniz yok."));
        }

        // Sadece gönderilen alanları güncelle
        if (petUpdates.getName() != null) {
            existingPet.setName(petUpdates.getName());
        }
        if (petUpdates.getSpecies() != null) {
            existingPet.setSpecies(petUpdates.getSpecies());
        }
        if (petUpdates.getBreed() != null) {
            existingPet.setBreed(petUpdates.getBreed());
        }
        if (petUpdates.getBirthDate() != null) {
            existingPet.setBirthDate(petUpdates.getBirthDate());
        }
        if (petUpdates.getGender() != null) {
            existingPet.setGender(petUpdates.getGender());
        }
        if (petUpdates.getDescription() != null) {
            existingPet.setDescription(petUpdates.getDescription());
        }
        if (petUpdates.getPhotoUrl() != null) {
            existingPet.setPhotoUrl(petUpdates.getPhotoUrl());
        }

        Pet savedPet = petRepository.save(existingPet);
        return PetResponseDTO.fromPet(savedPet);
    }

    @Override
    public void deletePet(Long id, Long ownerId) {
        Pet pet = getPetEntityById(id);

        // Pet'in sahibi kontrolü
        if (!pet.getOwner().getId().equals(ownerId)) {
            throw new BaseException(new ErrorMessage(StatusCodeEnum.FORBIDDEN_ERROR, "Bu pet'i silme yetkiniz yok."));
        }

        petRepository.delete(pet);
    }

    @Override
    public List<PetResponseDTO> getPetsBySpecies(Pet.PetSpecies species) {
        return petRepository.findBySpecies(species).stream()
                .map(PetResponseDTO::fromPet)
                .collect(Collectors.toList());
    }

    @Override
    public List<PetResponseDTO> searchPetsByName(String name) {
        return petRepository.findByNameContainingIgnoreCase(name).stream()
                .map(PetResponseDTO::fromPet)
                .collect(Collectors.toList());
    }

    private Pet getPetEntityById(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new BaseException(new ErrorMessage(StatusCodeEnum.NOT_FOUND, "Pet bulunamadı.")));
    }
}
