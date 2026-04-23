package com.vitagroup.dq.domain.config;

import com.vitagroup.dq.domain.enums.DataQualityDimension;
import com.vitagroup.dq.domain.rules.ValidationRule;
import com.vitagroup.dq.domain.valueobjects.CodeSystemReference;
import com.vitagroup.dq.domain.valueobjects.DataPath;
import com.vitagroup.dq.domain.valueobjects.Range;
import com.vitagroup.dq.domain.valueobjects.TimeWindow;

import java.util.*;

/**
 * Configuration for a data quality metric.
 * This is an immutable configuration object.
 */
public final class MetricConfiguration {
    
    private final String metricId;
    private final String metricName;
    private final DataQualityDimension dimension;
    private final String description;
    private final List<DataPath> dataPaths;
    private final TimeWindow timeWindow;
    private final List<ValidationRule> validationRules;
    private final CodeSystemReference codeSystem;
    private final List<Object> validValues;
    private final Range acceptableRange;
    private final Double similarityThreshold;
    private final Map<String, Object> customParameters;
    
    private MetricConfiguration(Builder builder) {
        this.metricId = builder.metricId;
        this.metricName = builder.metricName;
        this.dimension = builder.dimension;
        this.description = builder.description != null ? builder.description : "";
        this.dataPaths = builder.dataPaths != null ? new ArrayList<>(builder.dataPaths) : new ArrayList<>();
        this.timeWindow = builder.timeWindow;
        this.validationRules = builder.validationRules != null ? new ArrayList<>(builder.validationRules) : new ArrayList<>();
        this.codeSystem = builder.codeSystem;
        this.validValues = builder.validValues != null ? new ArrayList<>(builder.validValues) : new ArrayList<>();
        this.acceptableRange = builder.acceptableRange;
        this.similarityThreshold = builder.similarityThreshold;
        this.customParameters = builder.customParameters != null ? new HashMap<>(builder.customParameters) : new HashMap<>();
    }
    
    public String getMetricId() {
        return metricId;
    }
    
    public String getMetricName() {
        return metricName;
    }
    
    public DataQualityDimension getDimension() {
        return dimension;
    }
    
    public String getDescription() {
        return description;
    }
    
    // Optional getters
    
    public Optional<TimeWindow> getTimeWindowOptional() {
        return Optional.ofNullable(timeWindow);
    }
    
    public Optional<CodeSystemReference> getCodeSystemOptional() {
        return Optional.ofNullable(codeSystem);
    }
    
    public Optional<Range> getAcceptableRangeOptional() {
        return Optional.ofNullable(acceptableRange);
    }
    
    public Optional<Double> getSimilarityThresholdOptional() {
        return Optional.ofNullable(similarityThreshold);
    }
    
    // Safe getters with defaults
    
    public List<DataPath> getDataPaths() {
        return dataPaths != null ? Collections.unmodifiableList(dataPaths) : Collections.emptyList();
    }
    
    public List<ValidationRule> getValidationRules() {
        return validationRules != null ? Collections.unmodifiableList(validationRules) : Collections.emptyList();
    }
    
    public List<Object> getValidValues() {
        return validValues != null ? Collections.unmodifiableList(validValues) : Collections.emptyList();
    }
    
    public Map<String, Object> getCustomParameters() {
        return customParameters != null ? Collections.unmodifiableMap(customParameters) : Collections.emptyMap();
    }
    
    /**
     * Get a custom parameter value by key
     */
    public Optional<Object> getCustomParameter(String key) {
        return Optional.ofNullable(customParameters != null ? customParameters.get(key) : null);
    }
    
    /**
     * Get a custom parameter value with type casting
     */
    @SuppressWarnings("unchecked")
    public <T> Optional<T> getCustomParameter(String key, Class<T> type) {
        Object value = customParameters != null ? customParameters.get(key) : null;
        if (value != null && type.isInstance(value)) {
            return Optional.of((T) value);
        }
        return Optional.empty();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MetricConfiguration that = (MetricConfiguration) o;
        return Objects.equals(metricId, that.metricId) &&
               Objects.equals(metricName, that.metricName) &&
               dimension == that.dimension &&
               Objects.equals(description, that.description) &&
               Objects.equals(dataPaths, that.dataPaths) &&
               Objects.equals(timeWindow, that.timeWindow) &&
               Objects.equals(validationRules, that.validationRules) &&
               Objects.equals(codeSystem, that.codeSystem) &&
               Objects.equals(validValues, that.validValues) &&
               Objects.equals(acceptableRange, that.acceptableRange) &&
               Objects.equals(similarityThreshold, that.similarityThreshold) &&
               Objects.equals(customParameters, that.customParameters);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(metricId, metricName, dimension, description, dataPaths, timeWindow, validationRules, codeSystem, validValues, acceptableRange, similarityThreshold, customParameters);
    }
    
    @Override
    public String toString() {
        return "MetricConfiguration(" +
               "metricId=" + metricId +
               ", metricName=" + metricName +
               ", dimension=" + dimension +
               ", description=" + description +
               ", dataPaths=" + dataPaths +
               ", timeWindow=" + timeWindow +
               ", validationRules=" + validationRules +
               ", codeSystem=" + codeSystem +
               ", validValues=" + validValues +
               ", acceptableRange=" + acceptableRange +
               ", similarityThreshold=" + similarityThreshold +
               ", customParameters=" + customParameters +
               ")";
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public Builder toBuilder() {
        Builder builder = new Builder()
            .metricId(this.metricId)
            .metricName(this.metricName)
            .dimension(this.dimension)
            .description(this.description)
            .timeWindow(this.timeWindow)
            .codeSystem(this.codeSystem)
            .acceptableRange(this.acceptableRange)
            .similarityThreshold(this.similarityThreshold);
        if (this.dataPaths != null) {
            builder.dataPaths.addAll(this.dataPaths);
        }
        if (this.validationRules != null) {
            builder.validationRules.addAll(this.validationRules);
        }
        if (this.validValues != null) {
            builder.validValues.addAll(this.validValues);
        }
        if (this.customParameters != null) {
            builder.customParameters.putAll(this.customParameters);
        }
        return builder;
    }
    
    public static class Builder {
        private String metricId;
        private String metricName;
        private DataQualityDimension dimension;
        private String description;
        private List<DataPath> dataPaths = new ArrayList<>();
        private TimeWindow timeWindow;
        private List<ValidationRule> validationRules = new ArrayList<>();
        private CodeSystemReference codeSystem;
        private List<Object> validValues = new ArrayList<>();
        private Range acceptableRange;
        private Double similarityThreshold;
        private Map<String, Object> customParameters = new HashMap<>();
        
        private Builder() {}
        
        public Builder metricId(String metricId) {
            this.metricId = metricId;
            return this;
        }
        
        public Builder metricName(String metricName) {
            this.metricName = metricName;
            return this;
        }
        
        public Builder dimension(DataQualityDimension dimension) {
            this.dimension = dimension;
            return this;
        }
        
        public Builder description(String description) {
            this.description = description;
            return this;
        }
        
        public Builder dataPath(DataPath dataPath) {
            this.dataPaths.add(dataPath);
            return this;
        }
        
        public Builder dataPaths(Collection<DataPath> dataPaths) {
            this.dataPaths.addAll(dataPaths);
            return this;
        }
        
        public Builder timeWindow(TimeWindow timeWindow) {
            this.timeWindow = timeWindow;
            return this;
        }
        
        public Builder validationRule(ValidationRule validationRule) {
            this.validationRules.add(validationRule);
            return this;
        }
        
        public Builder validationRules(Collection<ValidationRule> validationRules) {
            this.validationRules.addAll(validationRules);
            return this;
        }
        
        public Builder codeSystem(CodeSystemReference codeSystem) {
            this.codeSystem = codeSystem;
            return this;
        }
        
        public Builder validValue(Object validValue) {
            this.validValues.add(validValue);
            return this;
        }
        
        public Builder validValues(Collection<Object> validValues) {
            this.validValues.addAll(validValues);
            return this;
        }
        
        public Builder acceptableRange(Range acceptableRange) {
            this.acceptableRange = acceptableRange;
            return this;
        }
        
        public Builder similarityThreshold(Double similarityThreshold) {
            this.similarityThreshold = similarityThreshold;
            return this;
        }
        
        public Builder customParameter(String key, Object value) {
            this.customParameters.put(key, value);
            return this;
        }
        
        public Builder customParameters(Map<String, Object> customParameters) {
            this.customParameters.putAll(customParameters);
            return this;
        }
        
        public MetricConfiguration build() {
            return new MetricConfiguration(this);
        }
    }
}
