# Data Quality Dashboard Backend

A generic, extensible Java domain model for representing and executing data quality metrics across various healthcare data standards (OpenEHR, FHIR, etc.).

## Overview

This framework provides a complete domain model for implementing data quality validations based on the Kahn framework. It supports multiple data quality dimensions including:

- **Conformance**: Value sets, code systems, formats, computational rules
- **Completeness**: Required field presence, null checks
- **Plausibility**: Range validation, uniqueness, temporal consistency
- **Consistency**: Cross-field validation (extensible)
- **Timeliness**: Data currency (extensible)

## Key Features

- 🎯 **Generic & Extensible**: Easy to add new metric types and validation rules
- 📊 **Time-Series Analysis**: Built-in support for P-charts and temporal analysis
- 🔧 **Multiple Path Types**: Supports OpenEHR paths, JSONPath, and FHIR paths
- ⚡ **Async Execution**: Execute multiple metrics in parallel
- 🏗️ **Builder Pattern**: Fluent API for configuration
- 📝 **Immutable Domain Objects**: Thread-safe value objects and records
- 🔍 **Detailed Results**: Individual and aggregated validation results

## Project Structure

```
src/main/java/com/vitagroup/dq/
├── domain/
│   ├── enums/                  # Domain enumerations
│   │   ├── DataQualityDimension.java
│   │   ├── MetricStatus.java
│   │   ├── PathType.java
│   │   └── ...
│   ├── valueobjects/          # Immutable value objects
│   │   ├── DataPath.java
│   │   ├── TimeWindow.java
│   │   ├── CodeSystemReference.java
│   │   └── Range.java
│   ├── model/                 # Domain models
│   │   ├── DataElement.java
│   │   ├── ValidationResult.java
│   │   ├── AggregatedMetricResult.java
│   │   └── PeriodMetrics.java
│   ├── config/                # Configuration
│   │   └── MetricConfiguration.java
│   ├── rules/                 # Validation rules
│   │   └── ValidationRule.java
│   ├── metric/                # Metric implementations
│   │   ├── DataQualityMetric.java (abstract)
│   │   └── impl/
│   │       ├── CodeSystemConformanceMetric.java
│   │       ├── ValueRangeMetric.java
│   │       ├── CompletenessMetric.java
│   │       ├── RegexConformanceMetric.java
│   │       └── UniquenessMetric.java
│   └── service/               # Services
│       ├── MetricRegistry.java
│       └── MetricExecutor.java
└── example/
    └── DataQualityExample.java
```

## Quick Start

### 1. Build the Project

```bash
mvn clean install
```

### 2. Basic Usage Example

```java
// Create metric configuration
MetricConfiguration config = MetricConfiguration.builder()
    .metricId("icd10_conformance")
    .metricName("ICD10 Coding Validation")
    .dimension(DataQualityDimension.CONFORMANCE)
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
    .validValues(List.of("F17.7", "G70", "B35.6"))
    .customParameter("metric_type", "code_system_conformance")
    .build();

// Create metric instance
MetricRegistry registry = new MetricRegistry();
DataQualityMetric metric = registry.createMetric(config);

// Execute metric
Object dataSource = loadCompositions(); // Your data
AggregatedMetricResult result = metric.evaluate(dataSource);

// Access results
System.out.printf("Compliance: %.2f%%\n", result.getComplianceRate());
System.out.printf("Compliant: %d, Non-compliant: %d\n", 
    result.getCompliantCount(), 
    result.getNonCompliantCount());
```

### 3. Multiple Metrics Execution

```java
MetricExecutor executor = new MetricExecutor();

// Add multiple metrics
executor.addMetric(icd10Metric);
executor.addMetric(heightMetric);
executor.addMetric(genderMetric);

// Execute all synchronously
Map<String, AggregatedMetricResult> results = executor.executeAll(dataSource);

// Or execute asynchronously
CompletableFuture<Map<String, AggregatedMetricResult>> futureResults = 
    executor.executeAllAsync(dataSource);

// Clean up
executor.shutdown();
```

## Built-in Metric Types

| Metric Type | ID | Description |
|------------|-----|-------------|
| Code System Conformance | `code_system_conformance` | Validates codes against code systems (ICD10, LOINC, etc.) |
| Value Range | `value_range` | Validates numeric values within acceptable ranges |
| Completeness | `completeness` | Checks for required field presence |
| Regex Conformance | `regex_conformance` | Validates text format using regex patterns |
| Uniqueness | `uniqueness` | Detects duplicate values |

## Creating Custom Metrics

Extend `DataQualityMetric` to create custom validation logic:

```java
public class CustomMetric extends DataQualityMetric {
    
    public CustomMetric(MetricConfiguration config) {
        super(config);
    }
    
    @Override
    public List<DataElement> extractData(Object dataSource) {
        // Extract data elements from your source
        return elements;
    }
    
    @Override
    public ValidationResult validateElement(DataElement element) {
        // Validate single element
        boolean isValid = customValidationLogic(element);
        
        return ValidationResult.builder()
            .element(element)
            .status(isValid ? MetricStatus.COMPLIANT : MetricStatus.NON_COMPLIANT)
            .compliant(isValid)
            .actualValue(element.getExtractedValue())
            .validationMessage("Custom validation result")
            .build();
    }
}

// Register your custom metric
registry.register("custom_metric", CustomMetric::new);
```

## Time-Series Analysis

The framework automatically groups results by time periods for statistical process control:

```java
// Results grouped by configured time window
Map<String, PeriodMetrics> byPeriod = result.getResultsByPeriod();

for (Map.Entry<String, PeriodMetrics> entry : byPeriod.entrySet()) {
    String period = entry.getKey();  // e.g., "2005-W15"
    PeriodMetrics metrics = entry.getValue();
    
    System.out.printf("%s: %d/%d compliant (%.2f%%)\n",
        period,
        metrics.getCompliant(),
        metrics.getTotal(),
        metrics.getComplianceRate()
    );
}
```

## Requirements

- Java 21 or higher
- Maven 3.8+

## Dependencies

- **Lombok**: Reduces boilerplate code
- **SLF4J**: Logging facade
- **Jackson**: JSON processing
- **JUnit 5**: Testing framework

## Integration with Existing Systems

This framework is designed to integrate with your existing data extraction and loading mechanisms:

1. **Data Loading**: Implement data extraction in the `extractData()` method of your metrics
2. **Path Evaluation**: Integrate with your existing path evaluation logic (OpenEHR, JSONPath, etc.)
3. **Code Systems**: Load valid values from your code system files
4. **Results Export**: Use the result objects to generate reports, dashboards, or P-charts

## License

Copyright © 2026 vitagroup AG

## Contact

For questions or support, contact the Data Quality team at vitagroup.
