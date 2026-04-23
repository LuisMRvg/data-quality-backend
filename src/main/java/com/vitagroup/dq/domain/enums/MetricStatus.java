package com.vitagroup.dq.domain.enums;

/**
 * Status of metric evaluation for a data element.
 */
public enum MetricStatus {
    /**
     * Element meets all validation criteria
     */
    COMPLIANT("compliant"),
    
    /**
     * Element fails one or more validation criteria
     */
    NON_COMPLIANT("non_compliant"),
    
    /**
     * Unable to determine compliance (missing data, ambiguous rules, etc.)
     */
    UNKNOWN("unknown"),
    
    /**
     * Error occurred during validation
     */
    ERROR("error");
    
    private final String value;
    
    MetricStatus(String value) {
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
