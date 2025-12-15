package com.javacodingpractice.api.service;

public interface RateLimitService {
    boolean allowRequest(String identifier, boolean isAuthenticated);
}
