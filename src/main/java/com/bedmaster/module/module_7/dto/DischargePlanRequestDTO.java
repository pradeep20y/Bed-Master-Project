package com.bedmaster.module.module_7.dto;

import com.bedmaster.module.module_7.enums.DischargeStatus;

import java.time.LocalDate;
import java.util.Map;

public class DischargePlanRequestDTO {

    private Long stayID;
    private Long unitId;
    private LocalDate edd;
    private String disposition;
    private Map<String, Boolean> readinessChecklistJSON;
    private DischargeStatus status;

    public Long getStayID() { return stayID; }
    public void setStayID(Long stayID) { this.stayID = stayID; }

    public Long getUnitId() { return unitId; }
    public void setUnitId(Long unitId) { this.unitId = unitId; }

    public LocalDate getEdd() { return edd; }
    public void setEdd(LocalDate edd) { this.edd = edd; }

    public String getDisposition() { return disposition; }
    public void setDisposition(String disposition) { this.disposition = disposition; }

    public Map<String, Boolean> getReadinessChecklistJSON() { return readinessChecklistJSON; }
    public void setReadinessChecklistJSON(Map<String, Boolean> readinessChecklistJSON) { this.readinessChecklistJSON = readinessChecklistJSON; }

    public DischargeStatus getStatus() { return status; }
    public void setStatus(DischargeStatus status) { this.status = status; }
}
