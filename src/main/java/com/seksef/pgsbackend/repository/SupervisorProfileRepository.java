package com.seksef.pgsbackend.repository;

import com.seksef.pgsbackend.entity.SupervisorProfile;
import com.seksef.pgsbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SupervisorProfileRepository extends JpaRepository<SupervisorProfile, Long> {
    Optional<SupervisorProfile> findByUser(User user);
    Optional<SupervisorProfile> findByUserId(Long userId);
}
