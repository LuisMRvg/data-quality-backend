package com.vitagroup.dq.controller;

import com.vitagroup.dq.dto.MetricEvaluationRequest;
import com.vitagroup.dq.dto.MetricEvaluationResponse;
import com.vitagroup.dq.model.metricsconfig.MetricConfiguration;
import com.vitagroup.dq.model.results.AggregatedMetricResult;
import com.vitagroup.dq.service.MetricRegistry;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/metrics")
public class MetricController {

    private final MetricRegistry metricRegistry;

    public MetricController(MetricRegistry metricRegistry) {
        this.metricRegistry = metricRegistry;
    }

    @GetMapping("/types")
    public ResponseEntity<Set<String>> getMetricTypes() {
        return ResponseEntity.ok(metricRegistry.listMetrics());
    }

    @PostMapping("/evaluate")
    public ResponseEntity<MetricEvaluationResponse> evaluate(@RequestBody MetricEvaluationRequest request) {
        MetricConfiguration.Builder builder = MetricConfiguration.builder()
                .metricId(request.metricId)
                .metricName(request.metricName)
                .dimension(request.dimension)
                .description(request.description);

        if (request.dataPaths != null) {
            builder.dataPaths(request.dataPaths);
        }
        if (request.timeWindow != null) {
            builder.timeWindow(request.timeWindow);
        }
        if (request.codeSystem != null) {
            builder.codeSystem(request.codeSystem);
        }
        if (request.acceptableRange != null) {
            builder.acceptableRange(request.acceptableRange);
        }
        if (request.validValues != null) {
            builder.validValues(request.validValues);
        }
        if (request.customParameters != null) {
            builder.customParameters(request.customParameters);
        }

        MetricConfiguration config = builder.build();
        AggregatedMetricResult result = metricRegistry.createMetric(config).evaluate(null);
        return ResponseEntity.ok(MetricEvaluationResponse.from(result));
    }
}
