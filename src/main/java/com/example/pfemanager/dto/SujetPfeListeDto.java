package com.example.pfemanager.dto;

import com.example.pfemanager.model.StatutSujetPfe;

public record SujetPfeListeDto(
        Long id,
        String titre,
        String description,
        String technologies,
        String entrepriseAccueil,
        String encadrantProfessionnel,
        String porteur,
        String binome,
        StatutSujetPfe statut) {
}
