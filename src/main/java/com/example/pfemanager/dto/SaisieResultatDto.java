package com.example.pfemanager.dto;

import com.example.pfemanager.model.MentionPfe;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SaisieResultatDto(
        @NotNull @DecimalMin("0") @DecimalMax("20") BigDecimal note,
        @NotNull MentionPfe mention,
        @NotBlank String remarques) {
}
