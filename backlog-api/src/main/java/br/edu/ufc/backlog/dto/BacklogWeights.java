package br.edu.ufc.backlog.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BacklogWeights(
        @NotNull @Positive Double impact,
        @NotNull @Positive Double effort,
        @NotNull @Positive Double deadline
) {}
