package com.dayafabricflow.quality.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "corrective_actions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CorrectiveAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "action_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ncr_id", nullable = false)
    @JsonIgnore
    private NonConformanceReport ncr;

    @Column(name = "action_description", nullable = false)
    private String actionDescription;

    @Column(name = "assigned_to", nullable = false)
    private String assignedTo;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "completion_notes")
    private String completionNotes;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
