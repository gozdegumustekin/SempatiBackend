package com.example.sempati.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "pets")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Pet adı boş olamaz")
    @Size(min = 2, max = 50, message = "Pet adı 2-50 karakter arasında olmalı")
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull(message = "Pet türü seçilmelidir")
    @Enumerated(EnumType.STRING)
    @Column(name = "species", nullable = false)
    private PetSpecies species;

    @Size(max = 100, message = "Irk adı 100 karakterden fazla olamaz")
    @Column(name = "breed")
    private String breed;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Size(max = 10, message = "Cinsiyet 10 karakterden fazla olamaz")
    @Column(name = "gender")
    private String gender; // Erkek, Dişi

    @Size(max = 500, message = "Açıklama 500 karakterden fazla olamaz")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Size(max = 500, message = "Fotoğraf URL'si çok uzun")
    @Column(name = "photo_url")
    private String photoUrl;

    @NotNull(message = "Pet sahibi belirtilmelidir")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    @JsonIgnore
    private User owner;

    @Column(name = "created_at", updatable = false)
    private java.time.LocalDateTime createdAt;

    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }

    public enum PetSpecies {
        CAT("Kedi"),
        DOG("Köpek");

        private final String displayName;

        PetSpecies(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}

