package com.bedmaster.module.module_8.service;

import com.bedmaster.module.common.exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_8.dto.KpiSnapshotDTO;
import com.bedmaster.module.module_8.dto.OpsReportResponseDTO;
import com.bedmaster.module.module_8.entity.OpsReport;
import com.bedmaster.module.module_8.enums.ReportScope;
import com.bedmaster.module.module_8.mapper.OpsReportMapper;
import com.bedmaster.module.module_8.repository.OpsReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OpsReportService {

    private final OpsReportRepository repository;
    private final OpsReportMapper mapper;

    public OpsReportService(OpsReportRepository repository, OpsReportMapper mapper) {
        this.repository = repository;
        this.mapper     = mapper;
    }

    @Transactional
    public OpsReportResponseDTO save(KpiSnapshotDTO snapshot) {
        OpsReport saved = repository.save(mapper.toEntity(snapshot));
        return mapper.toResponseDTO(saved);
    }

    // Returns the most recently generated report — used for the live dashboard.
    @Transactional(readOnly = true)
    public OpsReportResponseDTO getLatest() {
        return repository.findFirstByOrderByGeneratedDateDesc()
                .map(mapper::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("No reports have been generated yet"));
    }

    @Transactional(readOnly = true)
    public List<OpsReportResponseDTO> listAll() {
        return repository.findAll().stream()
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OpsReportResponseDTO> listByScope(ReportScope scope) {
        return repository.findByScopeOrderByGeneratedDateDesc(scope).stream()
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OpsReportResponseDTO getById(Long id) {
        return repository.findById(id)
                .map(mapper::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("OpsReport", id));
    }
}
