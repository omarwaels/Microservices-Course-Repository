package com.ecommerce.saga.order.config;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    private final Tracer tracer;

    public RestTemplateConfig(Tracer tracer) {
        this.tracer = tracer;
    }

    private static final Logger log = LoggerFactory.getLogger(RestTemplateConfig.class);

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        RestTemplate rt = new RestTemplate();

        rt.getInterceptors().add((request, body, execution) -> {
            Span span = tracer.currentSpan();
            if (span != null) {
                String traceId = span.context().traceId();
                String spanId  = span.context().spanId();
                // Multi-header B3 – accepted by all B3 propagation configurations
                request.getHeaders().set("X-B3-TraceId", traceId);
                request.getHeaders().set("X-B3-SpanId",  spanId);
                request.getHeaders().set("X-B3-Sampled", "1");
                // Single-header B3 ('b3') – matches management.tracing.propagation.type=b3
                request.getHeaders().set("b3", traceId + "-" + spanId + "-1");
            }
            return execution.execute(request, body);
        });



        return rt;
    }
}
