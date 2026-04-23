package com.vitagroup.dq.model.metric.impl;

import com.vitagroup.dq.model.metricsconfig.MetricConfiguration;
import com.vitagroup.dq.model.enums.MetricStatus;
import com.vitagroup.dq.model.metric.DataQualityMetric;
import com.vitagroup.dq.model.results.DataElement;
import com.vitagroup.dq.model.results.ValidationResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates that required elements are present and not null.
 * Checks for data completeness at specified paths.
 */
public class CompletenessMetric extends DataQualityMetric {
    
    public CompletenessMetric(MetricConfiguration config) {
        super(config);
    }
    
    @Override
    public List<DataElement> extractData(Object dataSource) {
        // Placeholder implementation
        // Extract elements that should be present
        List<DataElement> elements = new ArrayList<>();
        
        // TODO: Integrate with your existing data extraction logic
        
        return elements;
    }
    
    @Override
    public ValidationResult validateElement(DataElement element) {
        Object value = element.getExtractedValue();
        
        // Check if element exists and is not null/empty
        boolean isPresent = value != null && !value.toString().isEmpty();
        
        String message = isPresent 
            ? "Element is present and not null" 
            : "Element is missing or null";
        
        return ValidationResult.builder()
            .element(element)
            .status(isPresent ? MetricStatus.COMPLIANT : MetricStatus.NON_COMPLIANT)
            .compliant(isPresent)
            .actualValue(value)
            .validationMessage(message)
            .build();
    }
}
