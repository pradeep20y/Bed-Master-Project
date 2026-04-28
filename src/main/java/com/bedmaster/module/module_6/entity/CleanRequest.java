package com.bedmaster.evs.entity;

import com.bedmaster.evs.enums.CleanRequestType;
import com.bedmaster.evs.enums.CleanStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;


@Entity
@Table(name = "CleanRequest")
@Builder
@Data
@AllArgsConstructor
public class CleanRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="CleanID")
    private Long cleanID;

    @Column(name="bedID",nullable = false)
    private Long bedID;

    @Enumerated(EnumType.STRING)
    @Column(name ="requestType",nullable = false)
    private CleanRequestType requestType;

    @Column(name="requestedBy",nullable = false)
    private Long requestedBy;

    @Column(name="requestedDate",nullable = false, updatable = false)
    private Instant requestedDate;

    private Instant startDate;
    private Instant completedDate;

    @Enumerated(EnumType.STRING)
    @Column(name="status",nullable = false)
    private CleanStatus status;

    @Column(name="notes" ,length = 1000)
    private String notes;

    @Version
    private Long version;
}