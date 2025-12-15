package com.javacodingpractice.api.repository;

import com.javacodingpractice.api.model.ApiUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApiUsageRepository extends JpaRepository<ApiUsage, UUID> {
    Optional<ApiUsage> findByIdentifier(String identifier);
}
