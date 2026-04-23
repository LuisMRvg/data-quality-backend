package com.vitagroup.dq.domain.enums;

/**
 * Sub-categories of conformance validation.
 */
public enum ConformanceType {
    /**
     * Conformance to value sets, code systems, and allowable values
     */
    VALUE_CONFORMANCE("value_conformance"),
    
    /**
     * Conformance to database constraints (foreign keys, uniqueness, etc.)
     */
    DB_CONSTRAINTS("db_constraints"),
    
    /**
     * Conformance to computational rules (calculated fields match expectations)
     */
    COMPUTATIONAL("computational");
    
    private final String value;
    
    ConformanceType(String value) {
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
