package com.vitagroup.dq.dto;

import com.vitagroup.dq.model.enums.DataQualityDimension;
import com.vitagroup.dq.model.valueobjects.CodeSystemReference;
import com.vitagroup.dq.model.valueobjects.DataPath;
import com.vitagroup.dq.model.valueobjects.Range;
import com.vitagroup.dq.model.valueobjects.TimeWindow;

import java.util.List;
import java.util.Map;

public class MetricEvaluationRequest {

    public String metricId;
    public String metricName;
    public DataQualityDimension dimension;
    public String description;
    public List<DataPath> dataPaths;
    public TimeWindow timeWindow;
    public CodeSystemReference codeSystem;
    public Range acceptableRange;
    public List<Object> validValues;
    public Map<String, Object> customParameters;
}
