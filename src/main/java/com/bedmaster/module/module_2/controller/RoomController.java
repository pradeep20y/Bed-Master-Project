package com.bedmaster.module.module_2.controller;

import com.bedmaster.module.module_2.dto.RoomRequestDTO;
import com.bedmaster.module.module_2.dto.RoomResponseDTO;
import com.bedmaster.module.module_2.dto.RoomStatusUpdateDTO;
import com.bedmaster.module.module_2.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Room APIs",
        description = "Operations related to rooms within hospital units"
)
@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER')")
    @Operation(
            summary = "Update room status",
            description = "Updates the status of a room (AVAILABLE / OOS)"
    )
    @PatchMapping("/{roomId}/status")
    public RoomResponseDTO updateRoomStatus(
            @Parameter(description = "Room ID", example = "200")
            @PathVariable Long roomId,
            @Valid @RequestBody RoomStatusUpdateDTO request) {

        return roomService.updateRoomStatus(roomId, request.getStatus());
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE','OPERATIONS')")
    @Operation(
            summary = "Get rooms by unit",
            description = "Returns all rooms under a given unit"
    )
    @GetMapping
    public List<RoomResponseDTO> getRoomsByUnit(
            @Parameter(description = "Unit ID", example = "100")
            @RequestParam Long unitId) {

        return roomService.getRoomsByUnit(unitId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a new room",
            description = "Creates a room under a unit with room number, gender, and status"
    )
    @PostMapping
    public RoomResponseDTO createRoom(@Valid @RequestBody RoomRequestDTO dto) {
        return roomService.createRoom(dto);
    }
}
