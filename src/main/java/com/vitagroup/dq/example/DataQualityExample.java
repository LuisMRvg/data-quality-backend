package com.vitagroup.dq.example;

import com.vitagroup.dq.domain.config.MetricConfiguration;
import com.vitagroup.dq.domain.enums.DataQualityDimension;
import com.vitagroup.dq.domain.enums.PathType;
import com.vitagroup.dq.domain.metric.DataQualityMetric;
import com.vitagroup.dq.domain.model.AggregatedMetricResult;
import com.vitagroup.dq.domain.model.PeriodMetrics;
import com.vitagroup.dq.domain.service.MetricExecutor;
import com.vitagroup.dq.domain.service.MetricRegistry;
import com.vitagroup.dq.domain.valueobjects.CodeSystemReference;
import com.vitagroup.dq.domain.valueobjects.DataPath;
import com.vitagroup.dq.domain.valueobjects.Range;
import com.vitagroup.dq.domain.valueobjects.TimeWindow;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Example demonstrating how to use the Data Quality framework.
 * 
 * This example shows:
 * 1. Creating metric configurations
 * 2. Registering and creating metrics
 * 3. Executing metrics
 * 4. Interpreting results
 */
public class DataQualityExample {
    
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DataQualityExample.class);
    
    public static void main(String[] args) {
        log.info("Starting Data Quality Example");
        
        // Example 1: ICD10 Code System Conformance
        exampleIcd10Conformance();
        
        // Example 2: Value Range Validation (Positive Height/Weight)
        exampleValueRange();
        
        // Example 3: Completeness Check
        exampleCompleteness();
        
        // Example 4: Multiple Metrics Execution
        exampleMultipleMetrics();
        
        log.info("Data Quality Example completed");
    }
    
    /**
     * Example 1: ICD10 Code System Conformance
     */
    private static void exampleIcd10Conformance() {
        log.info("\n=== Example 1: ICD10 Code System Conformance ===");
        
        // 1. Create metric configuration
        MetricConfiguration config = MetricConfiguration.builder()
            .metricId("icd10_conformance")
            .metricName("ICD10 Coding Validation")
            .dimension(DataQualityDimension.CONFORMANCE)
            .description("Validates that diagnosis codes are valid ICD10 codes")
            .dataPath(new DataPath(
                "/content[openEHR-EHR-EVALUATION.problem_diagnosis.v1]/data[at0001]/items[at0002]/value/value",
                PathType.OPENEHR
            ))
            .timeWindow(new TimeWindow(
                LocalDateTime.of(2005, 1, 1, 0, 0),
                LocalDateTime.of(2007, 1, 1, 0, 0),
                "weeks"
            ))
            .codeSystem(new CodeSystemReference("ICD10-GM", "2026"))
            .validValues(List.of("F17.7", "G70", "G71", "B35", "B35.6", "B37", "B37.0"))
            .customParameter("metric_type", "code_system_conformance")
            .build();
        
        // 2. Create metric instance
        MetricRegistry registry = new MetricRegistry();
        DataQualityMetric metric = registry.createMetric(config);
        
        // 3. Execute metric (you would provide your actual data source here)
        // Object compositions = loadCompositions();
        // AggregatedMetricResult result = metric.evaluate(compositions);
        
        log.info("Created ICD10 conformance metric: {}", config.getMetricName());
        log.info("Configuration: dimension={}, paths={}, timeWindow={}", 
            config.getDimension(),
            config.getDataPaths().size(),
            config.getTimeWindowOptional().isPresent() ? "configured" : "not configured"
        );
    }
    
    /**
     * Example 2: Value Range Validation
     */
    private static void exampleValueRange() {
        log.info("\n=== Example 2: Value Range Validation ===");
        
        // Configuration for height validation (must be positive)
        MetricConfiguration heightConfig = MetricConfiguration.builder()
            .metricId("height_positive")
            .metricName("Height Values Must Be Positive")
            .dimension(DataQualityDimension.PLAUSIBILITY)
            .description("Validates that height measurements are positive values")
            .dataPath(new DataPath(
                "/content[openEHR-EHR-OBSERVATION.height.v1]/data/events/data/items[at0004]/value/magnitude",
                PathType.OPENEHR
            ))
            .acceptableRange(Range.positive())
            .customParameter("metric_type", "value_range")
            .build();
        
        // Configuration for weight validation (0-500 kg range)
        MetricConfiguration weightConfig = MetricConfiguration.builder()
            .metricId("weight_range")
            .metricName("Weight Values Must Be In Valid Range")
            .dimension(DataQualityDimension.PLAUSIBILITY)
            .description("Validates that weight measurements are within 0-500 kg")
            .dataPath(new DataPath(
                "/content[openEHR-EHR-OBSERVATION.body_weight.v1]/data/events/data/items[at0004]/value/magnitude",
                PathType.OPENEHR
            ))
            .acceptableRange(new Range(0.0, 500.0))
            .customParameter("metric_type", "value_range")
            .build();
        
        MetricRegistry registry = new MetricRegistry();
        
        log.info("Created height metric: range={}", heightConfig.getAcceptableRangeOptional());
        log.info("Created weight metric: range={}", weightConfig.getAcceptableRangeOptional());
    }
    
    /**
     * Example 3: Completeness Check
     */
    private static void exampleCompleteness() {
        log.info("\n=== Example 3: Completeness Check ===");
        
        MetricConfiguration config = MetricConfiguration.builder()
            .metricId("gender_completeness")
            .metricName("Gender Field Must Not Be Null")
            .dimension(DataQualityDimension.COMPLETENESS)
            .description("Validates that gender field is present in all patient records")
            .dataPath(new DataPath("gender", PathType.FHIR))
            .timeWindow(new TimeWindow(
                LocalDateTime.of(2024, 1, 1, 0, 0),
                LocalDateTime.of(2024, 12, 31, 23, 59),
                "months"
            ))
            .customParameter("metric_type", "completeness")
            .build();
        
        log.info("Created completeness metric: {}", config.getMetricName());
        log.info("Will check {} data paths for presence", config.getDataPaths().size());
    }
    
    /**
     * Example 4: Execute Multiple Metrics
     */
    private static void exampleMultipleMetrics() {
        log.info("\n=== Example 4: Multiple Metrics Execution ===");
        
        MetricRegistry registry = new MetricRegistry();
        MetricExecutor executor = new MetricExecutor();
        
        // Create multiple metric configurations
        List<MetricConfiguration> configs = List.of(
            createSampleConfig("icd10_check", "code_system_conformance"),
            createSampleConfig("height_check", "value_range"),
            createSampleConfig("gender_check", "completeness")
        );
        
        // Create and add metrics to executor
        for (MetricConfiguration config : configs) {
            DataQualityMetric metric = registry.createMetric(config);
            executor.addMetric(metric);
        }
        
        log.info("Added {} metrics to executor", executor.getMetricCount());
        
        // Execute all metrics (you would provide your actual data source)
        // Object dataSource = loadData();
        // Map<String, AggregatedMetricResult> results = executor.executeAll(dataSource);
        
        // Process results
        // printResults(results);
        
        // Clean up
        executor.shutdown();
    }
    
    /**
     * Helper method to create a sample configuration
     */
    private static MetricConfiguration createSampleConfig(String id, String metricType) {
        return MetricConfiguration.builder()
            .metricId(id)
            .metricName("Sample Metric: " + id)
            .dimension(DataQualityDimension.CONFORMANCE)
            .description("Sample configuration for demonstration")
            .dataPath(new DataPath("/sample/path", PathType.OPENEHR))
            .customParameter("metric_type", metricType)
            .build();
    }
    
    /**
     * Helper method to print results (for demonstration)
     */
    private static void printResults(Map<String, AggregatedMetricResult> results) {
        log.info("\n=== Metric Results ===");
        
        for (Map.Entry<String, AggregatedMetricResult> entry : results.entrySet()) {
            String metricId = entry.getKey();
            AggregatedMetricResult result = entry.getValue();
            
            log.info("\nMetric: {}", metricId);
            log.info("  Total Elements: {}", result.getTotalElements());
            log.info("  Compliant: {} ({:.2f}%)", 
                result.getCompliantCount(), 
                result.getComplianceRate());
            log.info("  Non-Compliant: {} ({:.2f}%)", 
                result.getNonCompliantCount(), 
                result.getNonComplianceRate());
            
            // Print time-series data if available
            if (result.getPeriodCount() > 0) {
                log.info("  Time Periods Analyzed: {}", result.getPeriodCount());
                
                for (Map.Entry<String, PeriodMetrics> periodEntry : result.getResultsByPeriod().entrySet()) {
                    String period = periodEntry.getKey();
                    PeriodMetrics metrics = periodEntry.getValue();
                    
                    log.info("    {}: {}/{} compliant ({:.2f}%)", 
                        period, 
                        metrics.getCompliant(), 
                        metrics.getTotal(),
                        metrics.getComplianceRate());
                }
            }
        }
    }
}
