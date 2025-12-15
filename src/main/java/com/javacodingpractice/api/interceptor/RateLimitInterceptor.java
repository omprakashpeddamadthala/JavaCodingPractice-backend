package com.javacodingpractice.api.interceptor;

import com.javacodingpractice.api.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimitService rateLimitService;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler)
            throws Exception {
        if (!request.getRequestURI().startsWith("/v1/compile-java")) {
            return true;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isAuthenticated = authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal());

        String identifier;
        if (isAuthenticated && authentication != null) {
            identifier = authentication.getName(); // User ID or Email
        } else {
            identifier = request.getRemoteAddr(); // IP Address
        }

        if (!rateLimitService.allowRequest(identifier, isAuthenticated)) {
            response.setStatus(429);
            response.getWriter().write("Too Many Requests. Free limit exceeded for unauthenticated users.");
            return false;
        }

        return true;
    }
}
