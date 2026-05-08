package com.seksef.pgsbackend.repository;

import com.seksef.pgsbackend.entity.Internship;
import com.seksef.pgsbackend.entity.StudentProfile;
import com.seksef.pgsbackend.entity.SupervisorProfile;
import com.seksef.pgsbackend.enums.InternshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface InternshipRepository extends JpaRepository<Internship, Long> {
    List<Internship> findBySupervisor(SupervisorProfile supervisor);
    List<Internship> findByStatus(InternshipStatus status);
    long countByStatus(InternshipStatus status);

    @Query("SELECT i FROM Internship i WHERE i.application.student = :student")
    Optional<Internship> findByStudent(StudentProfile student);

    @Query("SELECT i FROM Internship i WHERE i.application.student = :student")
    List<Internship> findAllByStudent(StudentProfile student);
}
