package com.seksef.pgsbackend.repository;

import com.seksef.pgsbackend.entity.CompanyProfile;
import com.seksef.pgsbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyProfileRepository extends JpaRepository<CompanyProfile, Long> {
    Optional<CompanyProfile> findByUser(User user);
    Optional<CompanyProfile> findByUserId(Long userId);
}
