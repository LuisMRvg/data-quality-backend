package com.vitagroup.dq.model.metric.impl;

import com.vitagroup.dq.model.metricsconfig.MetricConfiguration;
import com.vitagroup.dq.model.enums.MetricStatus;
import com.vitagroup.dq.model.metric.DataQualityMetric;
import com.vitagroup.dq.model.results.DataElement;
import com.vitagroup.dq.model.results.ValidationResult;
import com.vitagroup.dq.model.valueobjects.Range;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates that numeric values fall within acceptable ranges.
 * Used for plausibility checks like "height/weight must be positive" or "age between 0-150".
 */
public class ValueRangeMetric extends DataQualityMetric {
    
    private final Range range;
    
    public ValueRangeMetric(MetricConfiguration config) {
        super(config);
        this.range = config.getAcceptableRangeOptional()
            .orElse(new Range(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));
    }
    
    @Override
    public List<DataElement> extractData(Object dataSource) {
        // Placeholder implementation
        // In a real implementation, extract numeric values from the data source
        List<DataElement> elements = new ArrayList<>();
        
        // TODO: Integrate with your existing data extraction logic
        
        return elements;
    }
    
    @Override
    public ValidationResult validateElement(DataElement element) {
        Object value = element.getExtractedValue();
        
        boolean isValid = false;
        String actualValueStr = String.valueOf(value);
        
        if (value instanceof Number number) {
            isValid = range.contains(number);
            actualValueStr = String.format("%.2f", number.doubleValue());
        }
        
        String message = String.format("Value %s is %s acceptable range %s", 
            actualValueStr, 
            isValid ? "within" : "outside",
            range);
        
        return ValidationResult.builder()
            .element(element)
            .status(isValid ? MetricStatus.COMPLIANT : MetricStatus.NON_COMPLIANT)
            .compliant(isValid)
            .actualValue(value)
            .expectedValue(range.toString())
            .validationMessage(message)
            .build();
    }
}
