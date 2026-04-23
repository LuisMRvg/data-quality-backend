package com.vitagroup.dq.model.results;

import java.util.Objects;

/**
 * Metrics for a specific time period.
 * Used in time-series analysis and P-charts.
 */
public final class PeriodMetrics {
    
    private final int total;
    private final int compliant;
    private final int nonCompliant;
    
    public PeriodMetrics(int total, int compliant, int nonCompliant) {
        this.total = total;
        this.compliant = compliant;
        this.nonCompliant = nonCompliant;
    }
    
    public int getTotal() {
        return total;
    }
    
    public int getCompliant() {
        return compliant;
    }
    
    public int getNonCompliant() {
        return nonCompliant;
    }
    
    /**
     * Calculate compliance rate as percentage
     */
    public double getComplianceRate() {
        return total > 0 ? (double) compliant / total * 100.0 : 0.0;
    }
    
    /**
     * Calculate non-compliance rate as percentage
     */
    public double getNonComplianceRate() {
        return total > 0 ? (double) nonCompliant / total * 100.0 : 0.0;
    }
    
    /**
     * Calculate compliance proportion (0.0 to 1.0)
     */
    public double getComplianceProportion() {
        return total > 0 ? (double) compliant / total : 0.0;
    }
    
    /**
     * Calculate non-compliance proportion (0.0 to 1.0)
     */
    public double getNonComplianceProportion() {
        return total > 0 ? (double) nonCompliant / total : 0.0;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PeriodMetrics that = (PeriodMetrics) o;
        return total == that.total &&
               compliant == that.compliant &&
               nonCompliant == that.nonCompliant;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(total, compliant, nonCompliant);
    }
    
    @Override
    public String toString() {
        return "PeriodMetrics(" +
               "total=" + total +
               ", compliant=" + compliant +
               ", nonCompliant=" + nonCompliant +
               ")";
    }
}
