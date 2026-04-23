package com.vitagroup.dq.dto;

import com.vitagroup.dq.model.results.AggregatedMetricResult;
import com.vitagroup.dq.model.results.PeriodMetrics;

import java.util.Map;

public class MetricEvaluationResponse {

    public int totalElements;
    public int compliantCount;
    public int nonCompliantCount;
    public int unknownCount;
    public int errorCount;
    public double complianceRate;
    public double nonComplianceRate;
    public int periodCount;
    public Map<String, PeriodMetrics> resultsByPeriod;

    public static MetricEvaluationResponse from(AggregatedMetricResult result) {
        MetricEvaluationResponse response = new MetricEvaluationResponse();
        response.totalElements = result.getTotalElements();
        response.compliantCount = result.getCompliantCount();
        response.nonCompliantCount = result.getNonCompliantCount();
        response.unknownCount = result.getUnknownCount();
        response.errorCount = result.getErrorCount();
        response.complianceRate = result.getComplianceRate();
        response.nonComplianceRate = result.getNonComplianceRate();
        response.periodCount = result.getPeriodCount();
        response.resultsByPeriod = result.getResultsByPeriod();
        return response;
    }
}
