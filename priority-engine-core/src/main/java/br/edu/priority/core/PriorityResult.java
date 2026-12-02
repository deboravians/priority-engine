package br.edu.priority.core;

import java.util.List;

public record PriorityResult<T>(T item, double score, List<Contribution> contributions) {

    public PriorityResult {
        contributions = List.copyOf(contributions);
    }

    public record Contribution(String criterion, double rawScore,
                               double normalizedWeight, double points) {
    }
}
