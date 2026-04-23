package com.vitagroup.dq.model.metric;

import com.vitagroup.dq.model.metricsconfig.MetricConfiguration;
import com.vitagroup.dq.model.enums.MetricStatus;
import com.vitagroup.dq.model.results.AggregatedMetricResult;
import com.vitagroup.dq.model.results.DataElement;
import com.vitagroup.dq.model.results.PeriodMetrics;
import com.vitagroup.dq.model.results.ValidationResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Abstract base class for all data quality metrics.
 * Each specific metric type implements this interface.
 */
public abstract class DataQualityMetric {
    
    protected final MetricConfiguration config;
    
    protected DataQualityMetric(MetricConfiguration config) {
        if (config == null) {
            throw new IllegalArgumentException("MetricConfiguration cannot be null");
        }
        this.config = config;
    }
    
    public MetricConfiguration getConfig() {
        return config;
    }
    
    /**
     * Extract relevant data elements from the source.
     * 
     * @param dataSource Source data (compositions, FHIR resources, etc.)
     * @return List of extracted data elements
     */
    public abstract List<DataElement> extractData(Object dataSource);
    
    /**
     * Validate a single data element against the metric rules.
     * 
     * @param element The data element to validate
     * @return ValidationResult for this element
     */
    public abstract ValidationResult validateElement(DataElement element);
    
    /**
     * Main evaluation method - orchestrates extraction and validation.
     * 
     * @param dataSource Source data to evaluate
     * @return Aggregated results across all elements
     */
    public AggregatedMetricResult evaluate(Object dataSource) {
        // Extract data
        List<DataElement> elements = extractData(dataSource);
        
        // Validate each element
        List<ValidationResult> results = elements.stream()
            .map(this::validateElement)
            .collect(Collectors.toList());
        
        // Aggregate results
        return aggregateResults(results);
    }
    
    /**
     * Aggregate individual validation results.
     */
    protected AggregatedMetricResult aggregateResults(List<ValidationResult> results) {
        long compliant = results.stream()
            .filter(r -> r.isCompliant() && r.getStatus() == MetricStatus.COMPLIANT)
            .count();
        
        long nonCompliant = results.stream()
            .filter(r -> !r.isCompliant() && r.getStatus() == MetricStatus.NON_COMPLIANT)
            .count();
        
        long unknown = results.stream()
            .filter(r -> r.getStatus() == MetricStatus.UNKNOWN)
            .count();
        
        long error = results.stream()
            .filter(r -> r.getStatus() == MetricStatus.ERROR)
            .count();
        
        // Group by time period if time window is configured
        Map<String, PeriodMetrics> byPeriod = new HashMap<>();
        config.getTimeWindowOptional().ifPresent(window -> {
            for (ValidationResult result : results) {
                result.getElement().getTimestampOptional().ifPresent(timestamp -> {
                    String periodKey = getPeriodKey(timestamp, window.granularity());
                    
                    byPeriod.compute(periodKey, (key, metrics) -> {
                        if (metrics == null) {
                            int total = 1;
                            int comp = result.isCompliant() ? 1 : 0;
                            int nonComp = result.isCompliant() ? 0 : 1;
                            return new PeriodMetrics(total, comp, nonComp);
                        } else {
                            int total = metrics.getTotal() + 1;
                            int comp = metrics.getCompliant() + (result.isCompliant() ? 1 : 0);
                            int nonComp = metrics.getNonCompliant() + (result.isCompliant() ? 0 : 1);
                            return new PeriodMetrics(total, comp, nonComp);
                        }
                    });
                });
            }
        });
        
        return AggregatedMetricResult.builder()
            .totalElements(results.size())
            .compliantCount((int) compliant)
            .nonCompliantCount((int) nonCompliant)
            .unknownCount((int) unknown)
            .errorCount((int) error)
            .resultsByPeriod(byPeriod)
            .individualResults(results)
            .build();
    }
    
    /**
     * Convert timestamp to period key based on granularity.
     */
    protected String getPeriodKey(LocalDateTime timestamp, String granularity) {
        String normalizedGranularity = granularity.toLowerCase();
        
        return switch (normalizedGranularity) {
            case "hour", "hours" -> timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00"));
            case "day", "days" -> timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            case "week", "weeks" -> {
                int weekOfYear = timestamp.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
                yield String.format("%d-W%02d", timestamp.getYear(), weekOfYear);
            }
            case "month", "months" -> timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            case "year", "years" -> timestamp.format(DateTimeFormatter.ofPattern("yyyy"));
            default -> timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        };
    }
}
