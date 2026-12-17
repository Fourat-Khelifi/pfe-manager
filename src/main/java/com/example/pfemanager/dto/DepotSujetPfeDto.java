package com.example.pfemanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DepotSujetPfeDto(
        @NotBlank String titre,
        @NotBlank String description,
        @NotBlank String technologies,
        @NotBlank String entrepriseAccueil,
        String encadrantProfessionnel,
        @Pattern(regexp = "\\d{8}", message = "Le matricule du binôme doit contenir 8 chiffres.") String matriculeBinome) {
}
