package com.fleet.bootstrap.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração Web.
 * TODO: Implementar autenticação/autorização (JWT, OAuth2, etc.)
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // TODO: Configurar CORS de forma restritiva em produção
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("*")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("*");
    }

    // TODO: Adicionar SecurityFilterChain com:
    // - JWT validation
    // - Rate limiting
    // - Request validation
}
