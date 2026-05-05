package com.bedmaster.module.module_1.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "user_units", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "unit_id"})
})
@Data
public class UserUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Long unitId;

    @Column(name = "is_primary", nullable = false)
    private boolean primary;

    @Column(nullable = false)
    private LocalDate assignedDate;

    @PrePersist
    protected void onCreate() {
        if (assignedDate == null) assignedDate = LocalDate.now();
    }
}
