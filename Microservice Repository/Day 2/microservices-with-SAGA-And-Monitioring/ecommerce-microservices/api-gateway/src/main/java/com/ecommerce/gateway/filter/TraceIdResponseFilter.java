package com.ecommerce.gateway.filter;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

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
 * NOTE: Spring Cloud Gateway is WebFlux (reactive), so this uses WebFilter,
 * not the servlet-based OncePerRequestFilter used by the other services.
 *
 * WHY beforeCommit — not doFinally:
 *   doFinally runs AFTER the reactive pipeline signals complete/error, at which
 *   point the response may already be committed and headers are immutable.
 *   beforeCommit() registers a callback that WebFlux executes just before it
 *   writes the status line and headers to the wire — headers are still mutable.
 *
 * Lombok is not a dependency of this module, so the constructor is explicit.
 */
@Component
public class TraceIdResponseFilter implements WebFilter {

    private final Tracer tracer;

    public TraceIdResponseFilter(Tracer tracer) {
        this.tracer = tracer;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        exchange.getResponse().beforeCommit(() -> {
            Span span = tracer.currentSpan();
            if (span != null) {
                exchange.getResponse().getHeaders().add("X-Trace-Id", span.context().traceId());
                exchange.getResponse().getHeaders().add("X-Span-Id",  span.context().spanId());
            }
            return Mono.empty();
        });
        return chain.filter(exchange);
    }
}
