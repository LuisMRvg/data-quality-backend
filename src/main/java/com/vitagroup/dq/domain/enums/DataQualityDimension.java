package com.vitagroup.dq.domain.enums;

/**
 * Main dimensions of data quality based on Kahn framework.
 * These represent the fundamental aspects of data quality assessment.
 */
public enum DataQualityDimension {
    /**
     * Conformance to defined standards, formats, and value sets
     */
    CONFORMANCE("conformance"),
    
    /**
     * Presence of required data elements
     */
    COMPLETENESS("completeness"),
    
    /**
     * Reasonableness and believability of data values
     */
    PLAUSIBILITY("plausibility"),
    
    /**
     * Agreement between related data elements
     */
    CONSISTENCY("consistency"),
    
    /**
     * Data currency and availability when needed
     */
    TIMELINESS("timeliness");
    
    private final String value;
    
    DataQualityDimension(String value) {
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
