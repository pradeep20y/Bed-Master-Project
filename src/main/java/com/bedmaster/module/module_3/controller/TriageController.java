package com.bedmaster.module.module_3.controller;


import com.bedmaster.module.module_3.DTO.TriageDTO;
import com.bedmaster.module.module_3.Service.Impl.TriageServiceImpl;
import com.bedmaster.module.module_3.entity.TriageNotes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TriageController {

    @Autowired
    TriageServiceImpl triageServiceImpl;

    @PostMapping ("triage/notes/{requestId}")
    public String createTriageNotes(@PathVariable Long requestId , @RequestBody TriageNotes triageNotes){

        triageServiceImpl.createTriageNotes(requestId,triageNotes);
        return "Triage Notes created successfully";
    }

    @GetMapping("/getNotes/{requestID}")
    public List<TriageDTO> getNotes(@PathVariable Long requestID){
        return triageServiceImpl.getNotes(requestID);
    }

    @DeleteMapping("/delete/note/{requestID}")
    public String deleteNote(@PathVariable Long requestID){
        return triageServiceImpl.deleteNote(requestID);
    }







}
