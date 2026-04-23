package com.vitagroup.dq.domain.enums;

/**
 * Type of path expression used for data extraction.
 */
public enum PathType {
    /**
     * OpenEHR path expression (e.g., /content[archetype_id]/data[at0001]/...)
     */
    OPENEHR("openehr"),
    
    /**
     * JSONPath expression (e.g., $.data.items[0].value)
     */
    JSON("json"),
    
    /**
     * FHIR path expression (e.g., Patient.gender)
     */
    FHIR("fhir");
    
    private final String value;
    
    PathType(String value) {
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
