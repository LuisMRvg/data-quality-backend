package com.vitagroup.dq.domain.rules;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Abstract base class for validation rules.
 * Subclasses implement specific validation logic.
 */
public abstract class ValidationRule {
    
    private final String ruleId;
    private final String ruleType;
    private final Map<String, Object> parameters;
    
    protected ValidationRule(String ruleId, String ruleType) {
        this(ruleId, ruleType, new HashMap<>());
    }
    
    protected ValidationRule(String ruleId, String ruleType, Map<String, Object> parameters) {
        this.ruleId = ruleId;
        this.ruleType = ruleType;
        this.parameters = new HashMap<>(parameters);
    }
    
    /**
     * Validate a value against this rule.
     * 
     * @param value The value to validate
     * @return true if validation passes, false otherwise
     */
    public abstract boolean validate(Object value);
    
    /**
     * Get validation error message when validation fails.
     * 
     * @param value The value that failed validation
     * @return Error message describing why validation failed
     */
    public abstract String getErrorMessage(Object value);
    
    /**
     * Get an immutable copy of the parameters
     */
    public Map<String, Object> getParameters() {
        return Collections.unmodifiableMap(parameters);
    }
    
    /**
     * Get a parameter value by key
     */
    protected Object getParameter(String key) {
        return parameters.get(key);
    }
    
    /**
     * Get a parameter value with a default
     */
    @SuppressWarnings("unchecked")
    protected <T> T getParameter(String key, T defaultValue) {
        Object value = parameters.get(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return (T) value;
        } catch (ClassCastException e) {
            return defaultValue;
        }
    }
}
