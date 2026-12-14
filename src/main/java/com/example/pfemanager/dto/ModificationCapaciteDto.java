package com.example.pfemanager.dto;

import jakarta.validation.constraints.NotNull;

public record ModificationCapaciteDto(@NotNull Integer nombreMaximumPfe) {
}
