package br.edu.priority.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class PriorityEngine<T> {

    private final List<WeightedCriterion<T>> criteria;
    private final double totalWeight;

    public PriorityEngine(List<WeightedCriterion<T>> criteria) {
        if (criteria == null) {
            throw new IllegalArgumentException("Criteria must not be null");
        }
        if (criteria.isEmpty()) {
            throw new IllegalArgumentException("At least one criterion is required");
        }

        Set<String> names = new HashSet<>();
        for (WeightedCriterion<T> criterion : criteria) {
            if (criterion == null) {
                throw new IllegalArgumentException("Criteria must not be null");
            }
            if (!names.add(criterion.name())) {
                throw new IllegalArgumentException("Duplicate criterion: " + criterion.name());
            }
        }

        this.criteria = List.copyOf(criteria);
        totalWeight = this.criteria.stream().mapToDouble(WeightedCriterion::weight).sum();
        if (!Double.isFinite(totalWeight)) {
            throw new IllegalArgumentException("Weight sum overflow");
        }
    }

    public PriorityResult<T> evaluate(T item) {
        Objects.requireNonNull(item, "item");
        List<PriorityResult.Contribution> contributions = new ArrayList<>();
        double total = 0;

        for (WeightedCriterion<T> criterion : criteria) {
            double score = criterion.criterion().evaluate(item);
            if (!Double.isFinite(score) || score < 0 || score > 100) {
                throw new IllegalArgumentException("Score outside [0,100]: " + criterion.name());
            }

            double normalizedWeight = criterion.weight() / totalWeight;
            double points = score * normalizedWeight;
            total += points;
            contributions.add(new PriorityResult.Contribution(
                    criterion.name(), score, normalizedWeight, points));
        }

        return new PriorityResult<>(item, total, contributions);
    }

    public List<PriorityResult<T>> rank(List<T> items) {
        List<PriorityResult<T>> results = new ArrayList<>();
        for (T item : items) {
            results.add(evaluate(item));
        }

        results.sort(Comparator.comparingDouble(PriorityResult<T>::score).reversed());
        return List.copyOf(results);
    }

    public SelectionResult<T> select(List<T> items, List<EligibilityRule<T>> rules) {
        List<EligibilityRule<T>> checks = List.copyOf(rules);
        List<T> accepted = new ArrayList<>();
        List<SelectionResult.Excluded<T>> excluded = new ArrayList<>();

        for (T item : List.copyOf(items)) {
            List<String> reasons = new ArrayList<>();
            for (EligibilityRule<T> rule : checks) {
                if (!rule.accepts(item)) {
                    reasons.add(Objects.requireNonNull(rule.name()));
                }
            }

            if (reasons.isEmpty()) {
                accepted.add(item);
            } else {
                excluded.add(new SelectionResult.Excluded<>(item, reasons));
            }
        }

        return new SelectionResult<>(rank(accepted), excluded);
    }
}
