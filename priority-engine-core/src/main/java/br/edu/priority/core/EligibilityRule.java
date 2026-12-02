package br.edu.priority.core;

public interface EligibilityRule<T> {
    String name();

    boolean accepts(T item);
}
