package com.javacodingpractice.api.service.impl;

import com.javacodingpractice.api.model.ApiUsage;
import com.javacodingpractice.api.repository.ApiUsageRepository;
import com.javacodingpractice.api.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RateLimitServiceImpl implements RateLimitService {

    private final ApiUsageRepository apiUsageRepository;
    private static final int FREE_LIMIT = 5;

    @Override
    @Transactional
    public boolean allowRequest(String identifier, boolean isAuthenticated) {
        if (isAuthenticated) {
            return true; // Use more complex logic later if needed
        }

        ApiUsage usage = apiUsageRepository.findByIdentifier(identifier)
                .orElseGet(() -> ApiUsage.builder()
                        .identifier(identifier)
                        .usageCount(0)
                        .build());

        if (usage.getUsageCount() >= FREE_LIMIT) {
            return false;
        }

        usage.setUsageCount(usage.getUsageCount() + 1);
        apiUsageRepository.save(usage);
        return true;
    }
}
