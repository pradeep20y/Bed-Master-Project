package com.bedmaster.module.module_3.Service;

import com.bedmaster.module.module_3.DTO.TriageDTO;
import com.bedmaster.module.module_3.entity.TriageNotes;

import java.util.List;

public interface TriageService {
    void createTriageNotes(Long requestId, TriageNotes triageNotes);
    List<TriageDTO> getNotes(Long requestID);
}
