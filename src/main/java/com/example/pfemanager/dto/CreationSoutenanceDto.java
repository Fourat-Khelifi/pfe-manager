package com.example.pfemanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreationSoutenanceDto(
        @NotNull LocalDate date,
        @NotNull LocalTime heure,
        @NotBlank String salle,
        @NotNull Long rapporteurId,
        @NotNull Long presidentId,
        Long membreId) {
}
