package com.bedmaster.module.module_8.mapper;

import com.bedmaster.module.module_8.dto.KpiSnapshotDTO;
import com.bedmaster.module.module_8.dto.OpsReportResponseDTO;
import com.bedmaster.module.module_8.entity.OpsReport;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class OpsReportMapper {

    public OpsReportResponseDTO toResponseDTO(OpsReport entity) {
        if (entity == null) return null;
        OpsReportResponseDTO dto = new OpsReportResponseDTO();
        dto.setReportID(entity.getReportID());
        dto.setScope(entity.getScope());
        dto.setScopeRefId(entity.getScopeRefId());
        dto.setGeneratedDate(entity.getGeneratedDate());
        dto.setMetrics(entity.getMetrics());
        return dto;
    }

    public OpsReport toEntity(KpiSnapshotDTO snapshot) {
        if (snapshot == null) return null;
        OpsReport entity = new OpsReport();
        entity.setScope(snapshot.getScope());
        entity.setScopeRefId(snapshot.getScopeRefId());
        entity.setMetrics(flatten(snapshot));
        return entity;
    }

    private Map<String, Double> flatten(KpiSnapshotDTO s) {
        Map<String, Double> m = new LinkedHashMap<>();
        putIfNotNull(m, "totalBeds", s.getTotalBeds());
        putIfNotNull(m, "occupiedBeds", s.getOccupiedBeds());
        putIfNotNull(m, "availableBeds", s.getAvailableBeds());
        putIfNotNull(m, "cleaningBeds", s.getCleaningBeds());
        putIfNotNull(m, "oosBeds", s.getOosBeds());
        putIfNotNull(m, "occupancyPct", s.getOccupancyPct());
        putIfNotNull(m, "avgWaitTimeMinutes", s.getAvgWaitTimeMinutes());
        putIfNotNull(m, "avgTurnaroundMinutes", s.getAvgTurnaroundMinutes());
        putIfNotNull(m, "avgLosDays", s.getAvgLosDays());
        putIfNotNull(m, "dischargesToday", s.getDischargesToday());
        putIfNotNull(m, "pendingDischarges", s.getPendingDischarges());
        putIfNotNull(m, "readyDischarges", s.getReadyDischarges());
        return m;
    }

    private void putIfNotNull(Map<String, Double> m, String k, Number v) {
        if (v != null) m.put(k, v.doubleValue());
    }
}
