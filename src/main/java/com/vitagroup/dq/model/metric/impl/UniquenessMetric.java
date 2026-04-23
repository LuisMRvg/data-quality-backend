package com.vitagroup.dq.model.metric.impl;

import com.vitagroup.dq.model.metricsconfig.MetricConfiguration;
import com.vitagroup.dq.model.enums.MetricStatus;
import com.vitagroup.dq.model.metric.DataQualityMetric;
import com.vitagroup.dq.model.results.AggregatedMetricResult;
import com.vitagroup.dq.model.results.DataElement;
import com.vitagroup.dq.model.results.ValidationResult;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Validates that identifiers are unique (no duplicates).
 * This metric must evaluate all elements together to detect duplicates.
 */
public class UniquenessMetric extends DataQualityMetric {
    
    public UniquenessMetric(MetricConfiguration config) {
        super(config);
    }
    
    @Override
    public List<DataElement> extractData(Object dataSource) {
        // Placeholder implementation
        // Extract identifier values
        List<DataElement> elements = new ArrayList<>();
        
        // TODO: Integrate with your existing data extraction logic
        
        return elements;
    }
    
    @Override
    public ValidationResult validateElement(DataElement element) {
        // This should not be called directly - use evaluate() instead
        // For uniqueness, we need to see all elements
        throw new UnsupportedOperationException(
            "UniquenessMetric must evaluate all elements together. Use evaluate() method instead."
        );
    }
    
    @Override
    public AggregatedMetricResult evaluate(Object dataSource) {
        // Extract all elements
        List<DataElement> elements = extractData(dataSource);
        
        // Group by value to find duplicates
        Map<Object, List<DataElement>> valueGroups = elements.stream()
            .collect(Collectors.groupingBy(DataElement::getExtractedValue));
        
        // Create validation results
        List<ValidationResult> results = new ArrayList<>();
        
        for (Map.Entry<Object, List<DataElement>> entry : valueGroups.entrySet()) {
            Object value = entry.getKey();
            List<DataElement> elementsWithValue = entry.getValue();
            boolean isUnique = elementsWithValue.size() == 1;
            
            for (DataElement element : elementsWithValue) {
                String message = isUnique 
                    ? "Value is unique"
                    : String.format("Value appears %d times (duplicate)", elementsWithValue.size());
                
                Map<String, Object> violationDetails = new HashMap<>();
                if (!isUnique) {
                    violationDetails.put("duplicate_count", elementsWithValue.size());
                    violationDetails.put("duplicate_ids", elementsWithValue.stream()
                        .map(DataElement::getElementId)
                        .collect(Collectors.toList()));
                }
                
                results.add(ValidationResult.builder()
                    .element(element)
                    .status(isUnique ? MetricStatus.COMPLIANT : MetricStatus.NON_COMPLIANT)
                    .compliant(isUnique)
                    .actualValue(value)
                    .validationMessage(message)
                    .violationDetails(violationDetails)
                    .build());
            }
        }
        
        // Aggregate results using parent method
        return aggregateResults(results);
    }
}
