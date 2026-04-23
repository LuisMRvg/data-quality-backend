package com.vitagroup.dq.service;

import com.vitagroup.dq.model.metricsconfig.MetricConfiguration;
import com.vitagroup.dq.model.metric.DataQualityMetric;
import com.vitagroup.dq.model.metric.impl.*;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Registry for all available metric types.
 * Provides factory methods to create metric instances based on configuration.
 */
@Service
public class MetricRegistry {
    
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MetricRegistry.class);
    
    private final Map<String, Function<MetricConfiguration, DataQualityMetric>> metricFactories;
    
    public MetricRegistry() {
        this.metricFactories = new ConcurrentHashMap<>();
        registerDefaultMetrics();
    }
    
    /**
     * Register default metric implementations
     */
    private void registerDefaultMetrics() {
        register("code_system_conformance", CodeSystemConformanceMetric::new);
        register("value_range", ValueRangeMetric::new);
        register("completeness", CompletenessMetric::new);
        register("regex_conformance", RegexConformanceMetric::new);
        register("uniqueness", UniquenessMetric::new);
        
        log.info("Registered {} default metric types", metricFactories.size());
    }
    
    /**
     * Register a custom metric implementation.
     * 
     * @param metricId Unique identifier for this metric type
     * @param factory Factory function to create instances
     */
    public void register(String metricId, Function<MetricConfiguration, DataQualityMetric> factory) {
        if (metricId == null || metricId.isBlank()) {
            throw new IllegalArgumentException("Metric ID cannot be null or blank");
        }
        if (factory == null) {
            throw new IllegalArgumentException("Factory cannot be null");
        }
        
        metricFactories.put(metricId, factory);
        log.debug("Registered metric type: {}", metricId);
    }
    
    /**
     * Create a metric instance from configuration.
     * 
     * @param config Metric configuration
     * @return Metric instance
     * @throws IllegalArgumentException if metric type is unknown
     */
    public DataQualityMetric createMetric(MetricConfiguration config) {
        String metricType = config.getCustomParameter("metric_type", String.class)
            .orElseThrow(() -> new IllegalArgumentException(
                "metric_type must be specified in configuration custom parameters"
            ));
        
        Function<MetricConfiguration, DataQualityMetric> factory = metricFactories.get(metricType);
        
        if (factory == null) {
            throw new IllegalArgumentException(
                "Unknown metric type: " + metricType + ". Available types: " + listMetrics()
            );
        }
        
        log.debug("Creating metric instance for type: {}", metricType);
        return factory.apply(config);
    }
    
    /**
     * List all registered metric types.
     * 
     * @return Set of registered metric type identifiers
     */
    public Set<String> listMetrics() {
        return Collections.unmodifiableSet(metricFactories.keySet());
    }
    
    /**
     * Check if a metric type is registered.
     * 
     * @param metricType The metric type to check
     * @return true if registered, false otherwise
     */
    public boolean isRegistered(String metricType) {
        return metricFactories.containsKey(metricType);
    }
    
    /**
     * Unregister a metric type.
     * 
     * @param metricType The metric type to unregister
     * @return true if the metric was registered and is now removed, false otherwise
     */
    public boolean unregister(String metricType) {
        boolean wasRegistered = metricFactories.remove(metricType) != null;
        if (wasRegistered) {
            log.debug("Unregistered metric type: {}", metricType);
        }
        return wasRegistered;
    }
    
    /**
     * Get the number of registered metric types.
     * 
     * @return Count of registered metrics
     */
    public int getRegisteredCount() {
        return metricFactories.size();
    }
}
