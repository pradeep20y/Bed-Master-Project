package com.bedmaster.module.module_2.service;

import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.module_2.dto.RoomRequestDTO;
import com.bedmaster.module.module_2.dto.RoomResponseDTO;
import com.bedmaster.module.module_2.entity.Room;

import com.bedmaster.module.module_2.entity.Unit;
import com.bedmaster.module.module_2.enums.UnitStatus;
import com.bedmaster.module.common.exceptions.UnitNotFoundException;
import com.bedmaster.module.module_2.repository.UnitRepository;

import com.bedmaster.module.module_2.enums.RoomGender;
import com.bedmaster.module.module_2.enums.RoomStatus;
import com.bedmaster.module.common.exceptions.InvalidStatusTransitionException;
import com.bedmaster.module.common.exceptions.RoomNotFoundException;
import com.bedmaster.module.module_2.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final UnitRepository unitRepository;


    public RoomService(RoomRepository roomRepository,
                       UnitRepository unitRepository
                       ) {
        this.roomRepository = roomRepository;
        this.unitRepository = unitRepository;
    }


    // ✅ GET – Rooms by Unit
    public List<RoomResponseDTO> getRoomsByUnit(Long unitId) {
        return roomRepository.findByUnitID(unitId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // ✅ PATCH – Update Room Status
    @AuditLog(action = "UPDATE_ROOM_STATUS")
    public RoomResponseDTO updateRoomStatus(Long roomId, String status) {

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RoomNotFoundException(roomId));

        Unit unit = unitRepository.findById(room.getUnitID())
                .orElseThrow(() -> new UnitNotFoundException(room.getUnitID()));

        if (unit.getStatus() == UnitStatus.INACTIVE) {
            throw new InvalidStatusTransitionException(
                    "Cannot update room status under inactive unit"
            );
        }

        String oldStatus = room.getStatus().name();

        try {
            room.setStatus(
                    RoomStatus.valueOf(status.toUpperCase())
            );
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusTransitionException(
                    "Invalid room status: " + status
            );
        }

        Room savedRoom = roomRepository.save(room);


        return convertToDto(savedRoom);
      }


    // ✅ POST – Create Room
    @AuditLog(action = "CREATE_ROOM")
    public RoomResponseDTO createRoom(RoomRequestDTO dto) {

        Unit unit = unitRepository.findById(dto.getUnitID())
                .orElseThrow(() ->
                        new UnitNotFoundException(dto.getUnitID())
                );

        // ✅ CROSS‑LEVEL RULE
        if (unit.getStatus() == UnitStatus.INACTIVE) {
            throw new InvalidStatusTransitionException(
                    "Cannot create room under inactive unit"
            );
        }

        Room room = new Room();
        room.setUnitID(dto.getUnitID());
        room.setRoomNumber(dto.getRoomNumber());

        try {
            room.setGender(
                    RoomGender.valueOf(dto.getGender().toUpperCase())
            );
            room.setStatus(
                    RoomStatus.valueOf(dto.getStatus().toUpperCase())
            );
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusTransitionException(
                    "Invalid room gender or status"
            );
        }

        return convertToDto(roomRepository.save(room));
    }

    // ✅ Entity → DTO
    private RoomResponseDTO convertToDto(Room room) {
        RoomResponseDTO dto = new RoomResponseDTO();
        dto.setRoomID(room.getRoomID());
        dto.setUnitID(room.getUnitID());
        dto.setRoomNumber(room.getRoomNumber());
        dto.setGender(room.getGender().name());
        dto.setStatus(room.getStatus().name());
        return dto;
    }
}