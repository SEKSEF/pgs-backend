package com.seksef.pgsbackend.entity;

import com.seksef.pgsbackend.enums.InternshipStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "internships")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Internship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", unique = true, nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_id")
    private SupervisorProfile supervisor;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private InternshipStatus status = InternshipStatus.ONGOING;

    private LocalDate startDate;
    private LocalDate endDate;

    private String reportUrl;

    @Column(length = 2000)
    private String supervisorNotes;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
