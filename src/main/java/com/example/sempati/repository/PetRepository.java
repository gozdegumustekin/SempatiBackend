package com.example.sempati.repository;

import com.example.sempati.model.Pet;
import com.example.sempati.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {

    List<Pet> findByOwner(User owner);

    List<Pet> findByOwnerId(Long ownerId);

    List<Pet> findBySpecies(Pet.PetSpecies species);

    List<Pet> findByNameContainingIgnoreCase(String name);

    @Query("SELECT p FROM Pet p WHERE p.owner.id = :ownerId AND p.species = :species")
    List<Pet> findByOwnerAndSpecies(@Param("ownerId") Long ownerId, @Param("species") Pet.PetSpecies species);

    @Query("SELECT p FROM Pet p WHERE p.owner.id = :ownerId AND LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Pet> findByOwnerAndNameContaining(@Param("ownerId") Long ownerId, @Param("name") String name);
}

