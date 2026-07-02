package com.aitrain.platform.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRouteConfig {

    @Value("${platform.backend.uri:http://localhost:8081}")
    private String backendUri;

    @Bean
    public RouteLocator platformRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("platform-api", r -> r.path("/api/**")
                        .uri(backendUri))
                .route("platform-swagger", r -> r.path("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
                        .uri(backendUri))
                .route("platform-actuator", r -> r.path("/actuator/**")
                        .uri(backendUri))
                .build();
    }
}
