package br.edu.priority.core;

@FunctionalInterface
public interface Criterion<T> {
    double evaluate(T item);
}
