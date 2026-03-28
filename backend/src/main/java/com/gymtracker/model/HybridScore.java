package com.gymtracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "hybrid_scores",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "scored_date"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HybridScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "strength_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal strengthScore;

    @Column(name = "endurance_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal enduranceScore;

    @Column(name = "consistency_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal consistencyScore;

    @Column(name = "total_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "scored_date", nullable = false)
    private LocalDate scoredDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
