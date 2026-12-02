package br.edu.ufc.maintenance.dto;

import br.edu.ufc.maintenance.model.Ticket;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record MaintenanceRequest(
        @NotNull @Valid MaintenanceWeights weights,
        @NotNull List<@NotNull @Valid Ticket> items
) {}
