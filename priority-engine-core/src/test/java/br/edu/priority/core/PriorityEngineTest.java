package br.edu.priority.core;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class PriorityEngineTest {

    private static final double EPS = 0.000001;

    private PriorityEngine<Integer> engine() {
        return new PriorityEngine<>(List.of(
                new WeightedCriterion<>("value", 1, value -> value)
        ));
    }

    private PriorityEngine<Integer> weighted(double weightA, double weightB) {
        return new PriorityEngine<>(List.of(
                new WeightedCriterion<>("A", weightA, value -> 100),
                new WeightedCriterion<>("B", weightB, value -> 20)
        ));
    }

    private EligibilityRule<Integer> rule(String name, Predicate<Integer> predicate) {
        return new EligibilityRule<>() {
            @Override
            public String name() {
                return name;
            }

            @Override
            public boolean accepts(Integer item) {
                return predicate.test(item);
            }
        };
    }

    @Test
    void weightedScore() {
        PriorityEngine<Integer> engine = weighted(3, 1);

        PriorityResult<Integer> result = engine.evaluate(0);

        assertEquals(80.0, result.score(), EPS);
    }

    @Test
    void proportionalWeights() {
        PriorityEngine<Integer> firstEngine = weighted(3, 1);
        PriorityEngine<Integer> secondEngine = weighted(30, 10);

        double firstScore = firstEngine.evaluate(0).score();
        double secondScore = secondEngine.evaluate(0).score();

        assertEquals(firstScore, secondScore, EPS);
    }

    @Test
    void descendingRanking() {
        PriorityEngine<Integer> engine = engine();
        List<Integer> items = List.of(10, 90, 50);

        List<PriorityResult<Integer>> result = engine.rank(items);

        assertEquals(3, result.size());
        assertEquals(90, result.get(0).item());
        assertEquals(50, result.get(1).item());
        assertEquals(10, result.get(2).item());
    }

    @Test
    void stableTies() {
        PriorityEngine<String> engine = new PriorityEngine<>(List.of(
                new WeightedCriterion<>("constant", 1, value -> 20)
        ));

        List<PriorityResult<String>> result = engine.rank(List.of("b", "a"));

        assertEquals(2, result.size());
        assertEquals("b", result.get(0).item());
        assertEquals("a", result.get(1).item());
    }

    @Test
    void emptyInput() {
        PriorityEngine<Integer> engine = engine();

        List<PriorityResult<Integer>> ranking = engine.rank(List.of());
        SelectionResult<Integer> result = engine.select(List.of(), List.of());

        assertTrue(ranking.isEmpty());
        assertTrue(result.ranked().isEmpty());
        assertTrue(result.excluded().isEmpty());
    }

    @Test
    void contributions() {
        PriorityEngine<Integer> engine = weighted(3, 1);

        PriorityResult<Integer> result = engine.evaluate(0);
        PriorityResult.Contribution first = result.contributions().get(0);

        assertEquals("A", first.criterion());
        assertEquals(100.0, first.rawScore(), EPS);
        assertEquals(0.75, first.normalizedWeight(), EPS);
        assertEquals(75.0, first.points(), EPS);

        double total = 0;

        for (PriorityResult.Contribution contribution : result.contributions()) {
            total += contribution.points();
        }

        assertEquals(result.score(), total, EPS);
    }

    @Test
    void invalidWeights() {
        double[] weights = {
                0, -1, Double.NaN, Double.POSITIVE_INFINITY
        };

        for (double weight : weights) {
            assertThrows(IllegalArgumentException.class,
                    () -> new WeightedCriterion<Integer>("A", weight, value -> value));
        }
    }

    @Test
    void invalidConfiguration() {
        assertThrows(IllegalArgumentException.class,
                () -> new PriorityEngine<Integer>(List.of()));

        assertThrows(IllegalArgumentException.class,
                () -> new WeightedCriterion<Integer>(" ", 1, value -> value));

        List<WeightedCriterion<Integer>> criteria = List.of(
                new WeightedCriterion<>("A", 1, value -> value),
                new WeightedCriterion<>("A", 2, value -> value)
        );

        assertThrows(IllegalArgumentException.class,
                () -> new PriorityEngine<>(criteria));

        assertThrows(IllegalArgumentException.class,
                () -> new PriorityEngine<Integer>(null));
    }

    @Test
    void invalidScores() {
        double[] scores = {
                -1, 101, Double.NaN, Double.POSITIVE_INFINITY
        };

        for (double score : scores) {
            PriorityEngine<Integer> engine = new PriorityEngine<>(List.of(
                    new WeightedCriterion<>("A", 1, value -> score)
            ));

            assertThrows(IllegalArgumentException.class,
                    () -> engine.evaluate(0));
        }
    }

    @Test
    void increasingScale() {
        assertEquals(50.0, Scales.increasing(5, 0, 10), EPS);
        assertEquals(0.0, Scales.increasing(-1, 0, 10), EPS);
        assertEquals(100.0, Scales.increasing(11, 0, 10), EPS);
    }

    @Test
    void decreasingScale() {
        assertEquals(80.0, Scales.decreasing(2, 0, 10), EPS);
        assertEquals(100.0, Scales.decreasing(-1, 0, 10), EPS);
        assertEquals(0.0, Scales.decreasing(11, 0, 10), EPS);
    }

    @Test
    void invalidScale() {
        assertThrows(IllegalArgumentException.class,
                () -> Scales.increasing(5, 10, 10));

        assertThrows(IllegalArgumentException.class,
                () -> Scales.increasing(Double.NaN, 0, 10));
    }

    @Test
    void eligibilityBeforeScoring() {
        PriorityEngine<Integer> engine = engine();

        List<Integer> items = List.of(101, 30, 90);
        EligibilityRule<Integer> limit = rule("outside range", value -> value <= 100);

        SelectionResult<Integer> result = engine.select(items, List.of(limit));

        assertEquals(2, result.ranked().size());
        assertEquals(90, result.ranked().get(0).item());
        assertEquals(30, result.ranked().get(1).item());

        assertEquals(1, result.excluded().size());
        assertEquals(101, result.excluded().get(0).item());
        assertEquals(List.of("outside range"), result.excluded().get(0).reasons());
    }

    @Test
    void allExclusionReasons() {
        PriorityEngine<Integer> engine = engine();

        EligibilityRule<Integer> firstRule = rule("A", value -> false);
        EligibilityRule<Integer> secondRule = rule("B", value -> false);

        SelectionResult<Integer> result = engine.select(
                List.of(10), List.of(firstRule, secondRule)
        );

        assertTrue(result.ranked().isEmpty());
        assertEquals(1, result.excluded().size());
        assertEquals(List.of("A", "B"), result.excluded().get(0).reasons());
    }

    @Test
    void defensiveCopies() {
        List<WeightedCriterion<Integer>> criteria = new ArrayList<>();
        criteria.add(new WeightedCriterion<>("A", 1, value -> value));

        PriorityEngine<Integer> engine = new PriorityEngine<>(criteria);

        criteria.clear();

        assertEquals(40.0, engine.evaluate(40).score(), EPS);

        List<Integer> items = new ArrayList<>(List.of(10, 90));
        EligibilityRule<Integer> limit = rule("low", value -> value > 20);

        SelectionResult<Integer> result = engine.select(items, List.of(limit));

        assertEquals(List.of(10, 90), items);

        assertThrows(UnsupportedOperationException.class,
                () -> result.ranked().clear());

        assertThrows(UnsupportedOperationException.class,
                () -> result.excluded().clear());

        assertThrows(UnsupportedOperationException.class,
                () -> result.excluded().get(0).reasons().clear());

        assertThrows(UnsupportedOperationException.class,
                () -> result.ranked().get(0).contributions().clear());
    }
}
