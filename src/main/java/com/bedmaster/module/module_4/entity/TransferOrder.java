// Purpose: JPA entity capturing a patient transfer request between beds/units.
// Changed: package moved from com.bedmaster.bed_service.entity to com.bedmaster.module.module_4.entity;
//          enum imports updated to the module_4 namespace; trailing stub comment removed.
package com.bedmaster.module.module_4.entity;

import com.bedmaster.module.module_4.enums.TransferReason;
import com.bedmaster.module.module_4.enums.TransferStatus;
import com.bedmaster.module.module_4.enums.TransferType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Transfer_Order")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transferId;

    private Long stayId;

    private Long fromUnitId;

    private Long fromBedId;

    private Long toUnitId;

    private Long toBedId;

    @Enumerated(EnumType.STRING)
    private TransferType transferType;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    @Enumerated(EnumType.STRING)
    private TransferReason reason;

    private String requestedBy;

    private LocalDateTime requestedDate;

    private LocalDateTime executedDate;
}
