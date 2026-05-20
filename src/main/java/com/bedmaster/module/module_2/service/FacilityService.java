package com.bedmaster.module.module_2.service;

import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.module_2.dto.FacilityRequestDTO;
import com.bedmaster.module.module_2.dto.FacilityResponseDTO;
import com.bedmaster.module.module_2.entity.Facility;
import com.bedmaster.module.module_2.entity.Unit;
import com.bedmaster.module.module_2.entity.Room;
import com.bedmaster.module.module_2.entity.Bed;
import com.bedmaster.module.module_2.enums.FacilityStatus;
import com.bedmaster.module.common.exceptions.InvalidStatusTransitionException;
import com.bedmaster.module.module_2.repository.FacilityRepository;
import com.bedmaster.module.module_2.repository.UnitRepository;
import com.bedmaster.module.module_2.repository.RoomRepository;
import com.bedmaster.module.module_2.repository.BedRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FacilityService {

    private final FacilityRepository facilityRepository;
    private final UnitRepository unitRepository;
    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;

    public FacilityService(FacilityRepository facilityRepository,
                           UnitRepository unitRepository,
                           RoomRepository roomRepository,
                           BedRepository bedRepository) {
        this.facilityRepository = facilityRepository;
        this.unitRepository = unitRepository;
        this.roomRepository = roomRepository;
        this.bedRepository = bedRepository;
    }

    public List<FacilityResponseDTO> getAllFacilities() {
        return facilityRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @AuditLog(action = "CREATE_FACILITY")
    public FacilityResponseDTO saveFacility(FacilityRequestDTO dto) {

        Facility facility = new Facility();
        facility.setName(dto.getName());
        facility.setCampus(dto.getCampus());

        try {
            facility.setStatus(
                    FacilityStatus.valueOf(dto.getStatus().toUpperCase())
            );
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusTransitionException(
                    "Invalid facility status: " + dto.getStatus()
            );
        }

        return convertToDto(facilityRepository.save(facility));
    }

    /**
     * Delete a facility and all its children (units → rooms → beds).
     * No foreign-key cascades exist at the JPA level (units/rooms/beds carry plain
     * facilityID/unitID/roomID columns, not @ManyToOne relationships), so we walk
     * the hierarchy manually in a single transaction.
     *
     * Note: this does NOT cascade into module_4 (BedAssignment, PatientStay) or
     * module_6 (CleanRequest, BedOOS). Those would prevent deletion if the database
     * enforces FK constraints. For a clean delete, ensure no active stays/assignments
     * reference beds under this facility before calling.
     */
    @Transactional
    @AuditLog(action = "DELETE_FACILITY")
    public void deleteFacility(Long facilityId) {
        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Facility not found with id: " + facilityId));

        List<Unit> units = unitRepository.findByFacilityID(facilityId);
        for (Unit unit : units) {
            List<Room> rooms = roomRepository.findByUnitID(unit.getUnitID());
            for (Room room : rooms) {
                List<Bed> beds = bedRepository.findByRoomID(room.getRoomID());
                bedRepository.deleteAll(beds);
            }
            roomRepository.deleteAll(rooms);
        }
        unitRepository.deleteAll(units);
        facilityRepository.delete(facility);
    }

    private FacilityResponseDTO convertToDto(Facility facility) {
        FacilityResponseDTO dto = new FacilityResponseDTO();
        dto.setFacilityID(facility.getFacilityID());
        dto.setName(facility.getName());
        dto.setCampus(facility.getCampus());
        dto.setStatus(facility.getStatus().name());
        return dto;
    }
}
