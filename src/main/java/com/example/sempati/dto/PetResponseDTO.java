package com.example.sempati.dto;

import com.example.sempati.model.Pet;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PetResponseDTO {

    private Long id;
    private String name;
    private Pet.PetSpecies species;
    private String breed;
    private LocalDate birthDate;
    private String gender;
    private String description;
    private String photoUrl;
    private Long ownerId;
    private String ownerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PetResponseDTO fromPet(Pet pet) {
        PetResponseDTO dto = new PetResponseDTO();
        dto.setId(pet.getId());
        dto.setName(pet.getName());
        dto.setSpecies(pet.getSpecies());
        dto.setBreed(pet.getBreed());
        dto.setBirthDate(pet.getBirthDate());
        dto.setGender(pet.getGender());
        dto.setDescription(pet.getDescription());
        dto.setPhotoUrl(pet.getPhotoUrl());
        dto.setOwnerId(pet.getOwner().getId());
        dto.setOwnerName(pet.getOwner().getName() + " " + pet.getOwner().getSurname());
        dto.setCreatedAt(pet.getCreatedAt());
        dto.setUpdatedAt(pet.getUpdatedAt());
        return dto;
    }
}
