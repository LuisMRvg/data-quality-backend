package com.vitagroup.dq.model.metric.impl;

import com.vitagroup.dq.model.metricsconfig.MetricConfiguration;
import com.vitagroup.dq.model.enums.MetricStatus;
import com.vitagroup.dq.model.metric.DataQualityMetric;
import com.vitagroup.dq.model.results.DataElement;
import com.vitagroup.dq.model.results.ValidationResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates that codes conform to a specified code system (ICD10, LOINC, SNOMED, etc.).
 * This metric checks if extracted code values exist in the configured list of valid values.
 */
public class CodeSystemConformanceMetric extends DataQualityMetric {
    
    public CodeSystemConformanceMetric(MetricConfiguration config) {
        super(config);
    }
    
    @Override
    public List<DataElement> extractData(Object dataSource) {
        // This is a placeholder implementation
        // In a real implementation, this would:
        // 1. Use the DataFilterEngine or similar to extract values
        // 2. Apply the configured data paths
        // 3. Filter by time window if configured
        
        List<DataElement> elements = new ArrayList<>();
        
        // TODO: Integrate with your existing DataFilterEngine
        // For now, returning empty list - override in your actual implementation
        
        return elements;
    }
    
    @Override
    public ValidationResult validateElement(DataElement element) {
        Object codeValue = element.getExtractedValue();
        
        // Check against valid values
        boolean isValid = config.getValidValues().contains(codeValue);
        
        String systemName = config.getCodeSystemOptional()
            .map(cs -> cs.system())
            .orElse("code system");
        
        String message = isValid 
            ? "Code validates against " + systemName
            : "Invalid code for " + systemName;
        
        return ValidationResult.builder()
            .element(element)
            .status(isValid ? MetricStatus.COMPLIANT : MetricStatus.NON_COMPLIANT)
            .compliant(isValid)
            .actualValue(codeValue)
            .validationMessage(message)
            .build();
    }
}
