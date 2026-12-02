package br.edu.ufc.maintenance.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MaintenanceWeights(
        @NotNull @Positive Double severity,
        @NotNull @Positive Double affectedPeople,
        @NotNull @Positive Double waitingHours
) {}
