package br.edu.ufc.backlog.dto;

import br.edu.ufc.backlog.model.BacklogItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record BacklogRequest(
        @NotNull @Valid BacklogWeights weights,
        @NotNull List<@NotNull @Valid BacklogItem> items
) {}
