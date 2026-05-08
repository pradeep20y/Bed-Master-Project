// Purpose: outgoing payload describing a saved transfer order.
// Changed: package moved from com.bedmaster.bed_service.dto.response to com.bedmaster.module.module_4.dto.response;
//          enum imports updated to the module_4 namespace.
package com.bedmaster.module.module_4.dto.response;

import com.bedmaster.module.module_4.enums.TransferReason;
import com.bedmaster.module.module_4.enums.TransferStatus;
import com.bedmaster.module.module_4.enums.TransferType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferOrderResponse {
    private Long transferId;
    private Long stayId;
    private Long fromUnitId;
    private Long fromBedId;
    private Long toUnitId;
    private Long toBedId;
    private TransferType transferType;
    private TransferStatus status;
    private TransferReason reason;
    private String requestedBy;
    private LocalDateTime requestedDate;
    private LocalDateTime executedDate;
}
