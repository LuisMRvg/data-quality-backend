package com.vitagroup.dq.service;

import com.vitagroup.dq.model.metric.DataQualityMetric;
import com.vitagroup.dq.model.results.AggregatedMetricResult;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Orchestrates execution of multiple data quality metrics.
 * Supports both synchronous and asynchronous execution.
 */
@Service
public class MetricExecutor {
    
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MetricExecutor.class);
    
    private final List<DataQualityMetric> metrics;
    private final ExecutorService executorService;
    
    public MetricExecutor() {
        this.metrics = new ArrayList<>();
        this.executorService = Executors.newWorkStealingPool();
    }
    
    public MetricExecutor(int parallelism) {
        this.metrics = new ArrayList<>();
        this.executorService = Executors.newFixedThreadPool(parallelism);
    }
    
    /**
     * Add a metric to be executed.
     * 
     * @param metric The metric to add
     */
    public void addMetric(DataQualityMetric metric) {
        if (metric == null) {
            throw new IllegalArgumentException("Metric cannot be null");
        }
        metrics.add(metric);
        log.debug("Added metric: {}", metric.getConfig().getMetricId());
    }
    
    /**
     * Add multiple metrics to be executed.
     * 
     * @param metricsToAdd Collection of metrics to add
     */
    public void addMetrics(Collection<DataQualityMetric> metricsToAdd) {
        if (metricsToAdd == null) {
            throw new IllegalArgumentException("Metrics collection cannot be null");
        }
        metricsToAdd.forEach(this::addMetric);
    }
    
    /**
     * Clear all registered metrics.
     */
    public void clearMetrics() {
        metrics.clear();
        log.debug("Cleared all metrics");
    }
    
    /**
     * Execute all registered metrics synchronously.
     * 
     * @param dataSource The data source to evaluate
     * @return Map of metric ID to aggregated results
     */
    public Map<String, AggregatedMetricResult> executeAll(Object dataSource) {
        log.info("Executing {} metrics synchronously", metrics.size());
        
        Map<String, AggregatedMetricResult> results = new LinkedHashMap<>();
        
        for (DataQualityMetric metric : metrics) {
            String metricId = metric.getConfig().getMetricId();
            
            try {
                log.debug("Executing metric: {}", metricId);
                long startTime = System.currentTimeMillis();
                
                AggregatedMetricResult result = metric.evaluate(dataSource);
                
                long duration = System.currentTimeMillis() - startTime;
                log.debug("Metric {} completed in {}ms with {}/{} compliant", 
                    metricId, duration, result.getCompliantCount(), result.getTotalElements());
                
                results.put(metricId, result);
                
            } catch (Exception e) {
                log.error("Error executing metric {}: {}", metricId, e.getMessage(), e);
                // Continue with other metrics even if one fails
            }
        }
        
        log.info("Completed execution of {} metrics", results.size());
        return results;
    }
    
    /**
     * Execute all registered metrics asynchronously.
     * 
     * @param dataSource The data source to evaluate
     * @return CompletableFuture with map of metric ID to aggregated results
     */
    public CompletableFuture<Map<String, AggregatedMetricResult>> executeAllAsync(Object dataSource) {
        log.info("Executing {} metrics asynchronously", metrics.size());
        
        List<CompletableFuture<Map.Entry<String, AggregatedMetricResult>>> futures = metrics.stream()
            .map(metric -> CompletableFuture.supplyAsync(() -> {
                String metricId = metric.getConfig().getMetricId();
                
                try {
                    log.debug("Executing metric asynchronously: {}", metricId);
                    long startTime = System.currentTimeMillis();
                    
                    AggregatedMetricResult result = metric.evaluate(dataSource);
                    
                    long duration = System.currentTimeMillis() - startTime;
                    log.debug("Async metric {} completed in {}ms with {}/{} compliant", 
                        metricId, duration, result.getCompliantCount(), result.getTotalElements());
                    
                    return Map.entry(metricId, result);
                    
                } catch (Exception e) {
                    log.error("Error executing async metric {}: {}", metricId, e.getMessage(), e);
                    throw new RuntimeException("Failed to execute metric: " + metricId, e);
                }
            }, executorService))
            .toList();
        
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
            .thenApply(v -> {
                Map<String, AggregatedMetricResult> results = futures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toMap(
                        Map.Entry::getKey, 
                        Map.Entry::getValue,
                        (a, b) -> b,
                        LinkedHashMap::new
                    ));
                
                log.info("Completed async execution of {} metrics", results.size());
                return results;
            });
    }
    
    /**
     * Get the number of registered metrics.
     * 
     * @return Count of registered metrics
     */
    public int getMetricCount() {
        return metrics.size();
    }
    
    /**
     * Get all registered metrics.
     * 
     * @return Unmodifiable list of metrics
     */
    public List<DataQualityMetric> getMetrics() {
        return Collections.unmodifiableList(metrics);
    }
    
    /**
     * Shutdown the executor service.
     * Call this when done to release resources.
     */
    public void shutdown() {
        log.info("Shutting down metric executor");
        executorService.shutdown();
    }
}
