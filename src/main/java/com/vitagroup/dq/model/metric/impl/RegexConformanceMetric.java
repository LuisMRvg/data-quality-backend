package com.vitagroup.dq.model.metric.impl;

import com.vitagroup.dq.model.metricsconfig.MetricConfiguration;
import com.vitagroup.dq.model.enums.MetricStatus;
import com.vitagroup.dq.model.metric.DataQualityMetric;
import com.vitagroup.dq.model.results.DataElement;
import com.vitagroup.dq.model.results.ValidationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validates text values against regex patterns.
 * Used for format conformance checks (phone numbers, email addresses, etc.).
 */
public class RegexConformanceMetric extends DataQualityMetric {
    
    private final Pattern pattern;
    private final String patternString;
    
    public RegexConformanceMetric(MetricConfiguration config) {
        super(config);
        
        this.patternString = config.getCustomParameter("regex_pattern", String.class)
            .orElseThrow(() -> new IllegalArgumentException("regex_pattern must be specified in customParameters"));
        
        this.pattern = Pattern.compile(patternString);
    }
    
    @Override
    public List<DataElement> extractData(Object dataSource) {
        // Placeholder implementation
        // Extract text values to validate
        List<DataElement> elements = new ArrayList<>();
        
        // TODO: Integrate with your existing data extraction logic
        
        return elements;
    }
    
    @Override
    public ValidationResult validateElement(DataElement element) {
        String value = String.valueOf(element.getExtractedValue());
        
        boolean isMatch = pattern.matcher(value).matches();
        
        String message = String.format("Value %s pattern %s",
            isMatch ? "matches" : "does not match",
            patternString);
        
        return ValidationResult.builder()
            .element(element)
            .status(isMatch ? MetricStatus.COMPLIANT : MetricStatus.NON_COMPLIANT)
            .compliant(isMatch)
            .actualValue(value)
            .expectedValue("Pattern: " + patternString)
            .validationMessage(message)
            .build();
    }
}
