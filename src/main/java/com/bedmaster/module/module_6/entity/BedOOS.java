package com.bedmaster.module.module_6.entity;

import com.bedmaster.module.module_6.enums.OOSReason;
import com.bedmaster.module.module_6.enums.OOSStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "BedOOS")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BedOOS {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long oosID;

    @Column(nullable = false)
    private Long bedID;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OOSReason reason;

    @Column(nullable = false, updatable = false)
    private Instant startDate;

    private Instant endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OOSStatus status;

    @Column(length = 1000)
    private String notes;

    @Version
    private Long version;
}