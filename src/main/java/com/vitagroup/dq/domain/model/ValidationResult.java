package com.vitagroup.dq.domain.model;

import com.vitagroup.dq.domain.enums.MetricStatus;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Result of validating a single data element.
 * This is an immutable domain object.
 */
public final class ValidationResult {
    
    private final DataElement element;
    private final MetricStatus status;
    private final boolean compliant;
    private final Object actualValue;
    private final Object expectedValue;
    private final String validationMessage;
    private final Map<String, Object> violationDetails;
    
    private ValidationResult(Builder builder) {
        this.element = builder.element;
        this.status = builder.status;
        this.compliant = builder.compliant;
        this.actualValue = builder.actualValue;
        this.expectedValue = builder.expectedValue;
        this.validationMessage = builder.validationMessage;
        this.violationDetails = builder.violationDetails != null ? builder.violationDetails : new HashMap<>();
    }
    
    public DataElement getElement() {
        return element;
    }
    
    public MetricStatus getStatus() {
        return status;
    }
    
    public boolean isCompliant() {
        return compliant;
    }
    
    public Object getActualValue() {
        return actualValue;
    }
    
    public Object getExpectedValue() {
        return expectedValue;
    }
    
    public String getValidationMessage() {
        return validationMessage;
    }
    
    public Map<String, Object> getViolationDetails() {
        return violationDetails;
    }
    
    /**
     * Get expected value as Optional
     */
    public Optional<Object> getExpectedValueOptional() {
        return Optional.ofNullable(expectedValue);
    }
    
    /**
     * Get validation message as Optional
     */
    public Optional<String> getValidationMessageOptional() {
        return Optional.ofNullable(validationMessage);
    }
    
    /**
     * Get a violation detail by key
     */
    public Optional<Object> getViolationDetail(String key) {
        return Optional.ofNullable(violationDetails.get(key));
    }
    
    /**
     * Check if this result indicates a failure
     */
    public boolean isFailure() {
        return !compliant || status == MetricStatus.ERROR;
    }
    
    /**
     * Check if this result indicates success
     */
    public boolean isSuccess() {
        return compliant && status == MetricStatus.COMPLIANT;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidationResult that = (ValidationResult) o;
        return compliant == that.compliant &&
               Objects.equals(element, that.element) &&
               status == that.status &&
               Objects.equals(actualValue, that.actualValue) &&
               Objects.equals(expectedValue, that.expectedValue) &&
               Objects.equals(validationMessage, that.validationMessage) &&
               Objects.equals(violationDetails, that.violationDetails);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(element, status, compliant, actualValue, expectedValue, validationMessage, violationDetails);
    }
    
    @Override
    public String toString() {
        return "ValidationResult(" +
               "element=" + element +
               ", status=" + status +
               ", compliant=" + compliant +
               ", actualValue=" + actualValue +
               ", expectedValue=" + expectedValue +
               ", validationMessage=" + validationMessage +
               ", violationDetails=" + violationDetails +
               ")";
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public Builder toBuilder() {
        return new Builder()
            .element(this.element)
            .status(this.status)
            .compliant(this.compliant)
            .actualValue(this.actualValue)
            .expectedValue(this.expectedValue)
            .validationMessage(this.validationMessage)
            .violationDetails(this.violationDetails);
    }
    
    public static class Builder {
        private DataElement element;
        private MetricStatus status;
        private boolean compliant;
        private Object actualValue;
        private Object expectedValue;
        private String validationMessage;
        private Map<String, Object> violationDetails;
        
        private Builder() {}
        
        public Builder element(DataElement element) {
            this.element = element;
            return this;
        }
        
        public Builder status(MetricStatus status) {
            this.status = status;
            return this;
        }
        
        public Builder compliant(boolean compliant) {
            this.compliant = compliant;
            return this;
        }
        
        public Builder actualValue(Object actualValue) {
            this.actualValue = actualValue;
            return this;
        }
        
        public Builder expectedValue(Object expectedValue) {
            this.expectedValue = expectedValue;
            return this;
        }
        
        public Builder validationMessage(String validationMessage) {
            this.validationMessage = validationMessage;
            return this;
        }
        
        public Builder violationDetails(Map<String, Object> violationDetails) {
            this.violationDetails = violationDetails;
            return this;
        }
        
        public ValidationResult build() {
            return new ValidationResult(this);
        }
    }
}
