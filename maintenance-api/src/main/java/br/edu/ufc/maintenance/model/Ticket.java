package br.edu.ufc.maintenance.model;

import jakarta.validation.constraints.*;

public record Ticket(
        @NotBlank String id,
        @NotBlank String title,
        @NotNull @Min(1) @Max(5) Integer severity,
        @NotNull @PositiveOrZero Integer affectedPeople,
        @NotNull @PositiveOrZero Integer waitingHours,
        @NotNull Boolean open
) {}
