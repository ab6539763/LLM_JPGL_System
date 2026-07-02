package com.aitrain.platform.bi.interfaces.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

@Data
public class DashboardOverviewVO {
    private LocalDate snapshotDate;
    private Map<String, MetricSnapshotVO> kpis;
}
