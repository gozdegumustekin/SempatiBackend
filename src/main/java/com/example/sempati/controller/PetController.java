package com.example.sempati.controller;

import com.example.sempati.dto.PetRequestDTO;
import com.example.sempati.dto.PetResponseDTO;
import com.example.sempati.enums.StatusCodeEnum;
import com.example.sempati.exception.BaseException;
import com.example.sempati.exception.ErrorMessage;
import com.example.sempati.jwt.JwtService;
import com.example.sempati.model.Pet;
import com.example.sempati.model.RootEntity;
import com.example.sempati.model.User;
import com.example.sempati.service.PetService;
import com.example.sempati.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
@CrossOrigin(origins = "*")
@Tag(name = "Pets", description = "Pet yönetimi işlemleri")
@SecurityRequirement(name = "bearerAuth")
public class PetController {

    private final PetService petService;
    private final JwtService jwtService;
    private final UserService userService;

    @Autowired
    public PetController(PetService petService, JwtService jwtService, UserService userService) {
        this.petService = petService;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Tüm petleri listele", description = "Sistemdeki tüm petleri getirir")
    public RootEntity<List<PetResponseDTO>> getAllPets() {
        List<PetResponseDTO> pets = petService.getAllPets();
        return RootEntity.success(pets);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Pet detayı", description = "ID'ye göre pet bilgilerini getirir")
    public RootEntity<PetResponseDTO> getPetById(@PathVariable Long id) {
        PetResponseDTO pet = petService.getPetById(id);
        return RootEntity.success(pet);
    }

    @GetMapping("/my-pets")
    @Operation(summary = "Kullanıcının petleri", description = "Giriş yapan kullanıcının petlerini getirir")
    public RootEntity<List<PetResponseDTO>> getMyPets(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        List<PetResponseDTO> pets = petService.getPetsByOwner(userId);
        return RootEntity.success(pets);
    }

    @GetMapping("/species/{species}")
    @Operation(summary = "Türe göre petler", description = "Belirtilen türdeki petleri getirir")
    public RootEntity<List<PetResponseDTO>> getPetsBySpecies(@PathVariable Pet.PetSpecies species) {
        List<PetResponseDTO> pets = petService.getPetsBySpecies(species);
        return RootEntity.success(pets);
    }

    @GetMapping("/search")
    @Operation(summary = "Pet arama", description = "İsim ile pet arar")
    public RootEntity<List<PetResponseDTO>> searchPetsByName(@RequestParam String name) {
        List<PetResponseDTO> pets = petService.searchPetsByName(name);
        return RootEntity.success(pets);
    }

    @PostMapping
    @Operation(summary = "Yeni pet oluştur", description = "Yeni pet kaydı oluşturur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pet oluşturuldu"),
            @ApiResponse(responseCode = "400", description = "Geçersiz veri")
    })
    public RootEntity<PetResponseDTO> createPet(@Valid @RequestBody PetRequestDTO request, HttpServletRequest httpRequest) {
        Long userId = getUserIdFromToken(httpRequest);

        // DTO'dan Pet entity'sine dönüştür
        Pet pet = new Pet();
        pet.setName(request.getName());
        pet.setSpecies(request.getSpecies());
        pet.setBreed(request.getBreed());
        pet.setBirthDate(request.getBirthDate());
        pet.setGender(request.getGender());
        pet.setDescription(request.getDescription());
        pet.setPhotoUrl(request.getPhotoUrl());

        PetResponseDTO createdPet = petService.createPet(pet, userId);
        return RootEntity.success(createdPet);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Pet güncelle", description = "Pet bilgilerini tamamen günceller")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pet güncellendi"),
            @ApiResponse(responseCode = "403", description = "Yetki yok")
    })
    public RootEntity<PetResponseDTO> updatePet(@PathVariable Long id, @Valid @RequestBody PetRequestDTO request, HttpServletRequest httpRequest) {
        Long userId = getUserIdFromToken(httpRequest);

        // DTO'dan Pet entity'sine dönüştür
        Pet updatedPet = new Pet();
        updatedPet.setName(request.getName());
        updatedPet.setSpecies(request.getSpecies());
        updatedPet.setBreed(request.getBreed());
        updatedPet.setBirthDate(request.getBirthDate());
        updatedPet.setGender(request.getGender());
        updatedPet.setDescription(request.getDescription());
        updatedPet.setPhotoUrl(request.getPhotoUrl());

        PetResponseDTO pet = petService.updatePet(id, updatedPet, userId);
        return RootEntity.success(pet);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Pet kısmi güncelleme", description = "Pet'in belirli alanlarını günceller")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pet güncellendi"),
            @ApiResponse(responseCode = "403", description = "Yetki yok")
    })
    public RootEntity<PetResponseDTO> patchPet(@PathVariable Long id, @Valid @RequestBody PetRequestDTO request, HttpServletRequest httpRequest) {
        Long userId = getUserIdFromToken(httpRequest);

        // DTO'dan Pet entity'sine dönüştür
        Pet petUpdates = new Pet();
        petUpdates.setName(request.getName());
        petUpdates.setSpecies(request.getSpecies());
        petUpdates.setBreed(request.getBreed());
        petUpdates.setBirthDate(request.getBirthDate());
        petUpdates.setGender(request.getGender());
        petUpdates.setDescription(request.getDescription());
        petUpdates.setPhotoUrl(request.getPhotoUrl());

        PetResponseDTO pet = petService.patchPet(id, petUpdates, userId);
        return RootEntity.success(pet);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Pet sil", description = "Pet kaydını siler")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pet silindi"),
            @ApiResponse(responseCode = "403", description = "Yetki yok")
    })
    public RootEntity<String> deletePet(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        petService.deletePet(id, userId);
        return RootEntity.success("Pet başarıyla silindi.");
    }

    // Token'dan user ID'sini çıkar
    private Long getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String email = jwtService.getUsername(token);
            User user = userService.findByEmail(email);
            return user.getId();
        }
        throw new BaseException(new ErrorMessage(StatusCodeEnum.UNAUTHORIZED_ERROR, "Geçersiz token"));
    }
}