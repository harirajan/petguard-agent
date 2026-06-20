package com.hari.petguardagent.repository;

import com.hari.petguardagent.entity.PetPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PetPolicyRepository extends JpaRepository<PetPolicy, Long> {
    Optional<PetPolicy> findBySessionId(String sessionId);
}