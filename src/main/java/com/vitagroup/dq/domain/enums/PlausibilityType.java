package com.vitagroup.dq.domain.enums;

/**
 * Sub-categories of plausibility validation.
 */
public enum PlausibilityType {
    /**
     * Uniqueness plausibility - values expected to be unique are not duplicated
     */
    UNIQUENESS("uniqueness"),
    
    /**
     * Atemporal plausibility - values are reasonable without considering time
     */
    ATEMPORAL("atemporal"),
    
    /**
     * Temporal plausibility - values are reasonable in their temporal context
     */
    TEMPORAL("temporal");
    
    private final String value;
    
    PlausibilityType(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public String toString() {
        return value;
    }
}
