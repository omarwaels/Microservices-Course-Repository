package com.ecommerce.saga.payment.filter;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Injects the active Micrometer trace/span IDs into every HTTP response as
 * custom headers, so callers can correlate their request with spans visible
 * in Tempo / Grafana without needing access to the internal log stream.
 *
 * <pre>
 *   X-Trace-Id: 5e0c93b7e3c82a1f4d6b8f2a1c3e5d7b
 *   X-Span-Id:  8a3f1d9c2e4b6f0d
 * </pre>
 *
 * Spring Boot + Micrometer Tracing propagates context between services
 * (inbound B3 headers → outbound B3 headers) but intentionally does NOT
 * echo trace IDs back in responses — this filter fills that gap.
 */
@Component
@RequiredArgsConstructor
public class TraceIdResponseFilter extends OncePerRequestFilter {

    private final Tracer tracer;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // ServerHttpObservationFilter (order HIGHEST_PRECEDENCE+1) already created the
        // span before this filter runs, so currentSpan() is non-null right here.
        // Headers MUST be written BEFORE filterChain.doFilter() — Spring MVC's
        // HttpMessageConverter calls response.flushBuffer() after writing the body,
        // which commits the response. Any addHeader() after that is silently ignored.
        Span span = tracer.currentSpan();
        if (span != null) {
            response.addHeader("X-Trace-Id", span.context().traceId());
            response.addHeader("X-Span-Id",  span.context().spanId());
        }
        filterChain.doFilter(request, response);
    }
}
