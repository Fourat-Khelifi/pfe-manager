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
        Long encadrantId,
        LocalDate dateSoutenance,
        LocalTime heureSoutenance,
        String salle,
        String rapporteur,
        Long rapporteurId,
        String president,
        Long presidentId,
        String membreJury,
        Long membreJuryId,
        BigDecimal note,
        MentionPfe mention,
        String remarques) {
}
