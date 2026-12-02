package br.edu.ufc.backlog.service;

import br.edu.priority.core.EligibilityRule;
import br.edu.priority.core.PriorityEngine;
import br.edu.priority.core.Scales;
import br.edu.priority.core.SelectionResult;
import br.edu.priority.core.WeightedCriterion;
import br.edu.ufc.backlog.dto.BacklogRequest;
import br.edu.ufc.backlog.dto.BacklogWeights;
import br.edu.ufc.backlog.model.BacklogItem;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BacklogService {

    public BacklogRequest examples() {
        BacklogWeights weights = new BacklogWeights(40.0, 20.0, 40.0);
        List<BacklogItem> items = List.of(
                new BacklogItem("B1", "Corrigir falha de login", 5, 2, 1, false),
                new BacklogItem("B2", "Exportar relatório", 4, 3, 15, false),
                new BacklogItem("B3", "Alterar tema visual", 2, 7, 30, false),
                new BacklogItem("B4", "Integração bloqueada", 5, 1, 0, true)
        );
        return new BacklogRequest(weights, items);
    }

    public SelectionResult<BacklogItem> prioritize(BacklogRequest request) {
        Set<String> ids = new HashSet<>();
        for (BacklogItem item : request.items()) {
            if (!ids.add(item.id())) {
                throw new IllegalArgumentException("ID duplicado: " + item.id());
            }
        }

        BacklogWeights weights = request.weights();
        List<WeightedCriterion<BacklogItem>> criteria = List.of(
                new WeightedCriterion<>("impact", weights.impact(),
                        item -> Scales.increasing(item.impact(), 1, 5)),
                new WeightedCriterion<>("effort", weights.effort(),
                        item -> Scales.decreasing(item.effort(), 1, 10)),
                new WeightedCriterion<>("deadline", weights.deadline(),
                        item -> Scales.decreasing(item.daysUntilDeadline(), 0, 30))
        );

        EligibilityRule<BacklogItem> unblocked = new EligibilityRule<>() {
            @Override
            public String name() {
                return "Dependência pendente";
            }

            @Override
            public boolean accepts(BacklogItem item) {
                return !item.blocked();
            }
        };

        PriorityEngine<BacklogItem> engine = new PriorityEngine<>(criteria);
        return engine.select(request.items(), List.of(unblocked));
    }
}
