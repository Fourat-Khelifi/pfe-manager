package com.example.pfemanager.dto;

import com.example.pfemanager.model.NiveauEtude;
import com.example.pfemanager.model.Specialite;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record InscriptionEtudiantDto(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        @NotBlank String nom,
        @NotBlank String prenom,
        @NotNull NiveauEtude niveau,
        @NotNull Specialite specialite,
        @NotBlank @Pattern(regexp = "\\d{8}", message = "Le matricule doit contenir exactement 8 chiffres.") String matricule) {
}
