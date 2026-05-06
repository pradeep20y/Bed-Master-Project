package com.bedmaster.module.module_6.entity;
import com.bedmaster.module.module_6.enums.CleanRequestType;
import com.bedmaster.module.module_6.enums.CleanStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "CleanRequest")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CleanRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cleanID;

    @Column(nullable = false)
    private Long bedID;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CleanRequestType requestType;

    @Column(nullable = false)
    private Long requestedBy;

    @Column(nullable = false, updatable = false)
    private Instant requestedDate;

    private Instant startDate;
    private Instant completedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CleanStatus status;

    @Column(length = 1000)
    private String notes;

    @Version
    private Long version;
}