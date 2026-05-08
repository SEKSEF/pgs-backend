package com.seksef.pgsbackend.repository;

import com.seksef.pgsbackend.entity.Application;
import com.seksef.pgsbackend.entity.InternshipOffer;
import com.seksef.pgsbackend.entity.StudentProfile;
import com.seksef.pgsbackend.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStudent(StudentProfile student);
    List<Application> findByOffer(InternshipOffer offer);
    List<Application> findByStatus(ApplicationStatus status);
    Optional<Application> findByStudentAndOffer(StudentProfile student, InternshipOffer offer);
    boolean existsByStudentAndOffer(StudentProfile student, InternshipOffer offer);
    long countByStatus(ApplicationStatus status);
}
