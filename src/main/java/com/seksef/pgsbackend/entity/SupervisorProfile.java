package com.seksef.pgsbackend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "supervisor_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupervisorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    private String department;
    private String specialization;
    private String phone;
}
