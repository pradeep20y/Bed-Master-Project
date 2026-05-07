package com.bedmaster.module.module_5.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Response DTO for POST /api/v1/routing/find-safe-beds.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FindSafeBedsResponse {

    private String status;
    private int safeBedsCount;
    private Map<String, Object> wardGroupings;      // keyed by ward name → List<Long> bedIds
    private List<BedMatchResponse> safeBeds;
    private List<BedMatchResponse> rejectionAudit;
}
