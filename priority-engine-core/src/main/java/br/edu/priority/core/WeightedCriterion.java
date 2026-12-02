package br.edu.priority.core;

public record WeightedCriterion<T>(String name, double weight, Criterion<T> criterion) {

    public WeightedCriterion {
        if (name == null || name.isBlank() || criterion == null) {
            throw new IllegalArgumentException("Criterion needs a name and positive finite weight");
        }
        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException("Criterion needs a name and positive finite weight");
        }
    }
}
