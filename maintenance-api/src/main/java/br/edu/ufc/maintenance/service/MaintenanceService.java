package br.edu.ufc.maintenance.service;

import br.edu.priority.core.EligibilityRule;
import br.edu.priority.core.PriorityEngine;
import br.edu.priority.core.Scales;
import br.edu.priority.core.SelectionResult;
import br.edu.priority.core.WeightedCriterion;
import br.edu.ufc.maintenance.dto.MaintenanceRequest;
import br.edu.ufc.maintenance.dto.MaintenanceWeights;
import br.edu.ufc.maintenance.model.Ticket;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class MaintenanceService {

    public MaintenanceRequest examples() {
        MaintenanceWeights weights = new MaintenanceWeights(50.0, 30.0, 20.0);
        List<Ticket> items = List.of(
                new Ticket("M1", "Laboratório sem energia", 5, 80, 6, true),
                new Ticket("M2", "Projetor com defeito", 3, 40, 24, true),
                new Ticket("M3", "Ar-condicionado", 2, 30, 48, true),
                new Ticket("M4", "Rede reparada", 5, 100, 48, false)
        );
        return new MaintenanceRequest(weights, items);
    }

    public SelectionResult<Ticket> prioritize(MaintenanceRequest request) {
        Set<String> ids = new HashSet<>();
        for (Ticket ticket : request.items()) {
            if (!ids.add(ticket.id())) {
                throw new IllegalArgumentException("ID duplicado: " + ticket.id());
            }
        }

        MaintenanceWeights weights = request.weights();
        List<WeightedCriterion<Ticket>> criteria = List.of(
                new WeightedCriterion<>("severity", weights.severity(),
                        ticket -> Scales.increasing(ticket.severity(), 1, 5)),
                new WeightedCriterion<>("affectedPeople", weights.affectedPeople(),
                        ticket -> Scales.increasing(ticket.affectedPeople(), 0, 100)),
                new WeightedCriterion<>("waitingHours", weights.waitingHours(),
                        ticket -> Scales.increasing(ticket.waitingHours(), 0, 48))
        );

        EligibilityRule<Ticket> openTicket = new EligibilityRule<>() {
            @Override
            public String name() {
                return "Chamado encerrado";
            }

            @Override
            public boolean accepts(Ticket ticket) {
                return ticket.open();
            }
        };

        PriorityEngine<Ticket> engine = new PriorityEngine<>(criteria);
        return engine.select(request.items(), List.of(openTicket));
    }
}
