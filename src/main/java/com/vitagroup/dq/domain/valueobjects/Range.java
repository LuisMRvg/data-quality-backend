package com.vitagroup.dq.domain.valueobjects;

/**
 * Immutable value object representing a numeric range for validation.
 */
public record Range(double min, double max) {
    
    public Range {
        if (min > max) {
            throw new IllegalArgumentException("Min value (" + min + ") must be <= max value (" + max + ")");
        }
        if (Double.isNaN(min) || Double.isNaN(max)) {
            throw new IllegalArgumentException("Range values cannot be NaN");
        }
    }
    
    /**
     * Check if a value is within this range (inclusive)
     */
    public boolean contains(double value) {
        return value >= min && value <= max;
    }
    
    /**
     * Check if a value is within this range (inclusive)
     */
    public boolean contains(Number value) {
        if (value == null) {
            return false;
        }
        return contains(value.doubleValue());
    }
    
    @Override
    public String toString() {
        return String.format("[%.2f, %.2f]", min, max);
    }
    
    /**
     * Create a range that allows only positive values (> 0)
     */
    public static Range positive() {
        return new Range(Double.MIN_VALUE, Double.MAX_VALUE);
    }
    
    /**
     * Create a range that allows only non-negative values (>= 0)
     */
    public static Range nonNegative() {
        return new Range(0.0, Double.MAX_VALUE);
    }
}
