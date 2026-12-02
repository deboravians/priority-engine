package br.edu.priority.core;

public final class Scales {

    private Scales() {
    }

    public static double increasing(double value, double min, double max) {
        if (!Double.isFinite(value) || !Double.isFinite(min) || !Double.isFinite(max)
                || max <= min || !Double.isFinite(max - min)) {
            throw new IllegalArgumentException("Invalid scale");
        }
        if (value <= min) {
            return 0;
        }
        if (value >= max) {
            return 100;
        }

        return 100 * ((value - min) / (max - min));
    }

    public static double decreasing(double value, double min, double max) {
        return 100 - increasing(value, min, max);
    }
}
