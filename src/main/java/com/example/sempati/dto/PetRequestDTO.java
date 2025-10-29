package com.example.sempati.dto;

import com.example.sempati.model.Pet;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PetRequestDTO {

    @NotBlank(message = "Pet adı boş olamaz")
    @Size(min = 2, max = 50, message = "Pet adı 2-50 karakter arasında olmalı")
    private String name;

    @NotNull(message = "Pet türü seçilmelidir")
    private Pet.PetSpecies species;

    @Size(max = 100, message = "Irk adı 100 karakterden fazla olamaz")
    private String breed;

    private LocalDate birthDate;

    @Size(max = 10, message = "Cinsiyet 10 karakterden fazla olamaz")
    private String gender;

    @Size(max = 500, message = "Açıklama 500 karakterden fazla olamaz")
    private String description;

    @Size(max = 500, message = "Fotoğraf URL'si çok uzun")
    private String photoUrl;
}
