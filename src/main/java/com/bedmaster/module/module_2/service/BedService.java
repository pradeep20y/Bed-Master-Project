package com.bedmaster.module.module_2.service;

import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.module_2.dto.BedReadinessResponseDTO;
import com.bedmaster.module.module_2.dto.BedRequestDTO;
import com.bedmaster.module.module_2.dto.BedResponseDTO;
import com.bedmaster.module.module_2.dto.RoutingBedDTO;
import com.bedmaster.module.module_2.entity.Bed;
import com.bedmaster.module.module_2.entity.Room;
import com.bedmaster.module.module_2.entity.Unit;
import com.bedmaster.module.module_2.entity.Facility;
import com.bedmaster.module.module_2.enums.BedStatus;
import com.bedmaster.module.module_2.enums.BedType;
import com.bedmaster.module.module_2.enums.RoomStatus;
import com.bedmaster.module.module_2.enums.UnitStatus;
import com.bedmaster.module.module_2.enums.FacilityStatus;
import com.bedmaster.module.common.exceptions.BedNotFoundException;
import com.bedmaster.module.common.exceptions.InvalidStatusTransitionException;
import com.bedmaster.module.common.exceptions.RoomNotFoundException;
import com.bedmaster.module.common.exceptions.UnitNotFoundException;
import com.bedmaster.module.common.exceptions.FacilityNotFoundException;
import com.bedmaster.module.module_2.repository.BedRepository;
import com.bedmaster.module.module_2.repository.RoomRepository;
import com.bedmaster.module.module_2.repository.UnitRepository;
import com.bedmaster.module.module_2.repository.FacilityRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BedService {

    private final BedRepository bedRepository;
    private final RoomRepository roomRepository;
    private final UnitRepository unitRepository;
    private final FacilityRepository facilityRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public BedService(BedRepository bedRepository,
                      RoomRepository roomRepository,
                      UnitRepository unitRepository,
                      FacilityRepository facilityRepository) {
        this.bedRepository = bedRepository;
        this.roomRepository = roomRepository;
        this.unitRepository = unitRepository;
        this.facilityRepository = facilityRepository;
    }
    private List<String> extractEnabledAttributes(String attributesJson) {
        try {
            Map<String, Boolean> map =
                    objectMapper.readValue(attributesJson, Map.class);

            return map.entrySet()
                    .stream()
                    .filter(entry -> Boolean.TRUE.equals(entry.getValue()))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            return List.of();
        }
    }

    public List<BedResponseDTO> getBedsByRoom(Long roomId) {
        return bedRepository.findByRoomID(roomId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @AuditLog(action = "UPDATE_BED_STATUS")
    public BedResponseDTO updateBedStatus(Long bedId, String status) {

        Bed bed = bedRepository.findById(bedId)
                .orElseThrow(() -> new BedNotFoundException(bedId));

        Room room = roomRepository.findById(bed.getRoomID())
                .orElseThrow(() -> new RoomNotFoundException(bed.getRoomID()));

        if (room.getStatus() == RoomStatus.OOS) {
            throw new InvalidStatusTransitionException(
                    "Cannot update bed status under OOS room"
            );
        }

        try {
            bed.setStatus(BedStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusTransitionException(
                    "Invalid bed status: " + status
            );
        }

        return convertToDto(bedRepository.save(bed));
    }

    public BedReadinessResponseDTO checkBedReadiness(Long bedId) {

        Bed bed = bedRepository.findById(bedId)
                .orElseThrow(() -> new BedNotFoundException(bedId));

        Room room = roomRepository.findById(bed.getRoomID())
                .orElseThrow(() -> new RoomNotFoundException(bed.getRoomID()));

        Unit unit = unitRepository.findById(room.getUnitID())
                .orElseThrow(() -> new UnitNotFoundException(room.getUnitID()));

        Facility facility = facilityRepository.findById(unit.getFacilityID())
                .orElseThrow(() -> new FacilityNotFoundException(unit.getFacilityID()));

        if (facility.getStatus() == FacilityStatus.INACTIVE) {
            return new BedReadinessResponseDTO(false, "FACILITY_INACTIVE");
        }

        if (unit.getStatus() == UnitStatus.INACTIVE) {
            return new BedReadinessResponseDTO(false, "UNIT_INACTIVE");
        }

        if (room.getStatus() == RoomStatus.OOS) {
            return new BedReadinessResponseDTO(false, "ROOM_OOS");
        }

        if (bed.getStatus() != BedStatus.AVAILABLE) {
            return new BedReadinessResponseDTO(false, "BED_NOT_AVAILABLE");
        }

        return new BedReadinessResponseDTO(true, null);
    }

    @AuditLog(action = "CREATE_BED")
    public BedResponseDTO createBed(BedRequestDTO dto) {

        Room room = roomRepository.findById(dto.getRoomID())
                .orElseThrow(() -> new RoomNotFoundException(dto.getRoomID()));

        if (room.getStatus() == RoomStatus.OOS) {
            throw new InvalidStatusTransitionException(
                    "Cannot create bed under OOS room"
            );
        }

        Bed bed = new Bed();
        bed.setRoomID(dto.getRoomID());
        bed.setBedNumber(dto.getBedNumber());

        try {
            bed.setBedType(BedType.valueOf(dto.getBedType().toUpperCase()));
            bed.setStatus(BedStatus.valueOf(dto.getStatus().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusTransitionException(
                    "Invalid bed type or status"
            );
        }

        // ✅ SAVE ATTRIBUTES JSON
        if (dto.getAttributes() != null) {
            try {
                bed.setAttributesJson(
                        objectMapper.writeValueAsString(dto.getAttributes())
                );
            } catch (Exception e) {
                throw new RuntimeException("Invalid attributes JSON", e);
            }
        }

        return convertToDto(bedRepository.save(bed));
    }



    public List<RoutingBedDTO> getAvailableBedsForRouting() {
        return bedRepository.findAll().stream()
                .filter(bed -> bed.getStatus() == BedStatus.AVAILABLE)
                .map(bed -> {
                    Room room = roomRepository.findById(bed.getRoomID()).orElse(null);
                    if (room == null) return null;

                    Unit unit = unitRepository.findById(room.getUnitID()).orElse(null);
                    if (unit == null) return null;

                    return new RoutingBedDTO(
                            bed.getBedID(),
                            extractEnabledAttributes(bed.getAttributesJson()),
                            room.getGender().name(),
                            unit.getSpecialty().name()
                    );
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }



    private BedResponseDTO convertToDto(Bed bed) {

        BedResponseDTO dto = new BedResponseDTO();

        // ✅ FIXED naming
        dto.setBedId(bed.getBedID());
        dto.setRoomID(bed.getRoomID());
        dto.setBedNumber(bed.getBedNumber());
        dto.setBedType(bed.getBedType().name());
        dto.setStatus(bed.getStatus().name());

        // ✅ Boolean JSON → List<String> (only true values)
        if (bed.getAttributesJson() != null) {
            dto.setAttributes(
                    extractEnabledAttributes(bed.getAttributesJson())
            );
        }

        return dto;
    }
}