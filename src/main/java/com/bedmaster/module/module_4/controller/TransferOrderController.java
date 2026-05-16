// Purpose: REST endpoints for the patient transfer-order workflow (create/approve/complete/cancel).
// Changed: package moved from com.bedmaster.bed_service.controller to com.bedmaster.module.module_4.controller;
//          DTO and service imports updated to the module_4 namespace.
package com.bedmaster.module.module_4.controller;

import com.bedmaster.module.module_4.dto.request.TransferOrderRequest;
import com.bedmaster.module.module_4.dto.response.TransferOrderResponse;
import com.bedmaster.module.module_4.service.TransferOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
@Tag(name = "Transfer Orders", description = "APIs for managing patient transfer orders between beds and units")
public class TransferOrderController {

    private final TransferOrderService transferOrderService;

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE')")
    @PostMapping
    @Operation(
            summary = "Create a transfer order",
            description = "Initiates a patient transfer request. Status starts as REQUESTED."
    )
    public ResponseEntity<TransferOrderResponse> createTransferOrder(@Valid @RequestBody TransferOrderRequest request) {
        log.info("POST /api/transfers - stayId={}, from bed {} to bed {}", request.getStayId(), request.getFromBedId(), request.getToBedId());
        return ResponseEntity.status(HttpStatus.CREATED).body(transferOrderService.createTransferOrder(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE','OPERATIONS')")
    @GetMapping
    @Operation(summary = "Get all transfer orders")
    public ResponseEntity<List<TransferOrderResponse>> getAllTransfers() {
        return ResponseEntity.ok(transferOrderService.getAllTransfers());
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE','OPERATIONS')")
    @GetMapping("/{id}")
    @Operation(summary = "Get transfer order by ID")
    public ResponseEntity<TransferOrderResponse> getTransferById(
            @Parameter(description = "Transfer order ID") @PathVariable Long id) {
        return ResponseEntity.ok(transferOrderService.getTransferById(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER')")
    @PutMapping("/{id}/approve")
    @Operation(
            summary = "Approve a transfer order",
            description = "Approves a transfer order. Must be in REQUESTED status."
    )
    public ResponseEntity<TransferOrderResponse> approveTransfer(
            @Parameter(description = "Transfer order ID") @PathVariable Long id) {
        return ResponseEntity.ok(transferOrderService.approveTransfer(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER')")
    @PutMapping("/{id}/complete")
    @Operation(
            summary = "Complete a transfer order",
            description = "Marks a transfer as completed and records the execution time. Must be in APPROVED status."
    )
    public ResponseEntity<TransferOrderResponse> completeTransfer(
            @Parameter(description = "Transfer order ID") @PathVariable Long id) {
        return ResponseEntity.ok(transferOrderService.completeTransfer(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE')")
    @PutMapping("/{id}/cancel")
    @Operation(
            summary = "Cancel a transfer order",
            description = "Cancels a transfer order. Cannot cancel a COMPLETED transfer."
    )
    public ResponseEntity<TransferOrderResponse> cancelTransfer(
            @Parameter(description = "Transfer order ID") @PathVariable Long id) {
        return ResponseEntity.ok(transferOrderService.cancelTransfer(id));
    }
}
