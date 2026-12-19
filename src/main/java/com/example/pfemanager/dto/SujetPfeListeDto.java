package com.example.pfemanager.dto;

import com.example.pfemanager.model.MentionPfe;
import com.example.pfemanager.model.StatutSujetPfe;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record SujetPfeListeDto(
        Long id,
        String titre,
        String description,
        String technologies,
        String entrepriseAccueil,
        String encadrantProfessionnel,
        String porteur,
        String binome,
        StatutSujetPfe statut,
        String encadrant,
        LocalDate dateSoutenance,
        LocalTime heureSoutenance,
        String salle,
        String rapporteur,
        String president,
        String membreJury,
        BigDecimal note,
        MentionPfe mention,
        String remarques) {
}
