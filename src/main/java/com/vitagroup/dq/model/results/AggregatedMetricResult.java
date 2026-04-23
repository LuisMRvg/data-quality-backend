package com.vitagroup.dq.model.results;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Aggregated results for a metric across multiple data elements.
 * This is an immutable model object containing summary statistics and detailed results.
 */
public final class AggregatedMetricResult {
    
    private final int totalElements;
    private final int compliantCount;
    private final int nonCompliantCount;
    private final int unknownCount;
    private final int errorCount;
    private final Map<String, PeriodMetrics> resultsByPeriod;
    private final List<ValidationResult> individualResults;
    
    private AggregatedMetricResult(Builder builder) {
        this.totalElements = builder.totalElements;
        this.compliantCount = builder.compliantCount;
        this.nonCompliantCount = builder.nonCompliantCount;
        this.unknownCount = builder.unknownCount;
        this.errorCount = builder.errorCount;
        this.resultsByPeriod = builder.resultsByPeriod != null ? builder.resultsByPeriod : new HashMap<>();
        this.individualResults = builder.individualResults != null ? builder.individualResults : new ArrayList<>();
    }
    
    public int getTotalElements() {
        return totalElements;
    }
    
    public int getCompliantCount() {
        return compliantCount;
    }
    
    public int getNonCompliantCount() {
        return nonCompliantCount;
    }
    
    public int getUnknownCount() {
        return unknownCount;
    }
    
    public int getErrorCount() {
        return errorCount;
    }
    
    public Map<String, PeriodMetrics> getResultsByPeriod() {
        return resultsByPeriod;
    }
    
    public List<ValidationResult> getIndividualResults() {
        return individualResults;
    }
    
    /**
     * Calculate compliance rate as percentage
     */
    public double getComplianceRate() {
        return totalElements > 0 ? (double) compliantCount / totalElements * 100.0 : 0.0;
    }
    
    /**
     * Calculate non-compliance rate as percentage
     */
    public double getNonComplianceRate() {
        return totalElements > 0 ? (double) nonCompliantCount / totalElements * 100.0 : 0.0;
    }
    
    /**
     * Calculate unknown rate as percentage
     */
    public double getUnknownRate() {
        return totalElements > 0 ? (double) unknownCount / totalElements * 100.0 : 0.0;
    }
    
    /**
     * Calculate error rate as percentage
     */
    public double getErrorRate() {
        return totalElements > 0 ? (double) errorCount / totalElements * 100.0 : 0.0;
    }
    
    /**
     * Get compliance proportion (0.0 to 1.0)
     */
    public double getComplianceProportion() {
        return totalElements > 0 ? (double) compliantCount / totalElements : 0.0;
    }
    
    /**
     * Check if there are any validation failures
     */
    public boolean hasFailures() {
        return nonCompliantCount > 0 || errorCount > 0;
    }
    
    /**
     * Check if all validations passed
     */
    public boolean allPassed() {
        return totalElements > 0 && compliantCount == totalElements;
    }
    
    /**
     * Get number of time periods analyzed
     */
    public int getPeriodCount() {
        return resultsByPeriod.size();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AggregatedMetricResult that = (AggregatedMetricResult) o;
        return totalElements == that.totalElements &&
               compliantCount == that.compliantCount &&
               nonCompliantCount == that.nonCompliantCount &&
               unknownCount == that.unknownCount &&
               errorCount == that.errorCount &&
               Objects.equals(resultsByPeriod, that.resultsByPeriod) &&
               Objects.equals(individualResults, that.individualResults);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(totalElements, compliantCount, nonCompliantCount, unknownCount, errorCount, resultsByPeriod, individualResults);
    }
    
    @Override
    public String toString() {
        return "AggregatedMetricResult(" +
               "totalElements=" + totalElements +
               ", compliantCount=" + compliantCount +
               ", nonCompliantCount=" + nonCompliantCount +
               ", unknownCount=" + unknownCount +
               ", errorCount=" + errorCount +
               ", resultsByPeriod=" + resultsByPeriod +
               ", individualResults=" + individualResults +
               ")";
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public Builder toBuilder() {
        return new Builder()
            .totalElements(this.totalElements)
            .compliantCount(this.compliantCount)
            .nonCompliantCount(this.nonCompliantCount)
            .unknownCount(this.unknownCount)
            .errorCount(this.errorCount)
            .resultsByPeriod(this.resultsByPeriod)
            .individualResults(this.individualResults);
    }
    
    public static class Builder {
        private int totalElements;
        private int compliantCount;
        private int nonCompliantCount;
        private int unknownCount;
        private int errorCount;
        private Map<String, PeriodMetrics> resultsByPeriod;
        private List<ValidationResult> individualResults;
        
        private Builder() {}
        
        public Builder totalElements(int totalElements) {
            this.totalElements = totalElements;
            return this;
        }
        
        public Builder compliantCount(int compliantCount) {
            this.compliantCount = compliantCount;
            return this;
        }
        
        public Builder nonCompliantCount(int nonCompliantCount) {
            this.nonCompliantCount = nonCompliantCount;
            return this;
        }
        
        public Builder unknownCount(int unknownCount) {
            this.unknownCount = unknownCount;
            return this;
        }
        
        public Builder errorCount(int errorCount) {
            this.errorCount = errorCount;
            return this;
        }
        
        public Builder resultsByPeriod(Map<String, PeriodMetrics> resultsByPeriod) {
            this.resultsByPeriod = resultsByPeriod;
            return this;
        }
        
        public Builder individualResults(List<ValidationResult> individualResults) {
            this.individualResults = individualResults;
            return this;
        }
        
        public AggregatedMetricResult build() {
            return new AggregatedMetricResult(this);
        }
    }
}
