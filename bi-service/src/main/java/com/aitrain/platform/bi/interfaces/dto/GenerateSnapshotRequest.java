package com.aitrain.platform.bi.interfaces.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class GenerateSnapshotRequest {
    private LocalDate snapshotDate;
}
