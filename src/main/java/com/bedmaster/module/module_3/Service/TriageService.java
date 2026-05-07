package com.bedmaster.module.module_3.Service;

import com.bedmaster.module.module_3.DTO.TriageNotesRequest;
import com.bedmaster.module.module_3.DTO.TriageResponse;

import java.util.List;

public interface TriageService {

    TriageResponse createTriageNotes(Long requestId, TriageNotesRequest dto);

    List<TriageResponse> getNotes(Long requestID);

    String deleteNote(Long triageID);
}
