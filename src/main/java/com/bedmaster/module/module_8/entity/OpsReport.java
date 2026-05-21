package com.bedmaster.module.module_8.entity;

import com.bedmaster.module.module_8.enums.ReportScope;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "ops_report")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpsReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportID;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportScope scope;

    private Long scopeRefId;

    @Column(nullable = false, updatable = false)
    private Instant generatedDate;

    @ElementCollection
    @CollectionTable(name = "ops_report_metrics", joinColumns = @JoinColumn(name = "report_id"))
    @MapKeyColumn(name = "metric_name")
    @Column(name = "metric_value")
    private Map<String, Double> metrics;

    @PrePersist
    private void onCreate() {
        if (generatedDate == null) {
            generatedDate = Instant.now();
        }
    }
}
