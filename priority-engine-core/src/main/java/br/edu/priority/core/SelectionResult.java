package br.edu.priority.core;

import java.util.List;

public record SelectionResult<T>(List<PriorityResult<T>> ranked, List<Excluded<T>> excluded) {

    public SelectionResult {
        ranked = List.copyOf(ranked);
        excluded = List.copyOf(excluded);
    }

    public record Excluded<T>(T item, List<String> reasons) {

        public Excluded {
            reasons = List.copyOf(reasons);
        }
    }
}
