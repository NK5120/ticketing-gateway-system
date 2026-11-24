package com.sit.api.gateway.filter;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE) // Ensures this runs first before any future Security filters
public class GatewayLoggingFilter extends OncePerRequestFilter {
	
	private static final Logger log = LoggerFactory.getLogger(GatewayLoggingFilter.class);
    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		long startTime = System.currentTimeMillis();

        // Generate or reuse a Correlation ID to trace requests across logs
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        
        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        String method = request.getMethod();
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        String fullPath = (query != null) ? uri + "?" + query : uri;

        log.info("[REQ] [{}] {} {} | Client IP: {}",
                correlationId, method, fullPath, request.getRemoteAddr());

        try {
            // Forward the request down the filter chain (to Gateway routing & downstream services)
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            log.info("[RES] [{}] {} {} -> Status: {} ({} ms)",
                    correlationId, method, fullPath, response.getStatus(), durationMs);
        }

	}

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Skip noisy actuator health checks if desired
        return request.getRequestURI().startsWith("/actuator");
    }

}
