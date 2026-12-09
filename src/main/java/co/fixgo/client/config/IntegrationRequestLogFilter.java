package co.fixgo.client.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Integration test only: one log line per /internal call (method, path, status, duration), so a run shows
 * the order in which calls were answered. No headers, no body.
 */
@Component
@Profile("integration")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class IntegrationRequestLogFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(IntegrationRequestLogFilter.class);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/internal/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long start = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            log.info("{} {} -> {} in {} ms", request.getMethod(), request.getRequestURI(), response.getStatus(),
                (System.nanoTime() - start) / 1_000_000);
        }
    }
}
