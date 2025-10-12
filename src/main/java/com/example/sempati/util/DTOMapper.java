package com.example.sempati.util;

import com.example.sempati.dto.PetRequestDTO;
import com.example.sempati.model.Pet;
import org.springframework.stereotype.Component;

@Component
public class DTOMapper {

    /**
     * PetRequestDTO'yu Pet entity'sine dönüştürür
     *
     * @param dto PetRequestDTO
     * @return Pet entity
     */
    public static Pet toPetEntity(PetRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        Pet pet = new Pet();
        pet.setName(dto.getName());
        pet.setSpecies(dto.getSpecies());
        pet.setBreed(dto.getBreed());
        pet.setBirthDate(dto.getBirthDate());
        pet.setGender(dto.getGender());
        pet.setDescription(dto.getDescription());
        pet.setPhotoUrl(dto.getPhotoUrl());

        return pet;
    }
}
