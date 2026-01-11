package com.fleet.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Aplicação principal Spring Boot.
 * Compõe todos os módulos da arquitetura hexagonal.
 */
@SpringBootApplication(scanBasePackages = "com.fleet")
@EntityScan(basePackages = "com.fleet.adapters.persistence.entity")
@EnableJpaRepositories(basePackages = "com.fleet.adapters.persistence")
@ConfigurationPropertiesScan(basePackages = "com.fleet")
public class FleetApplication {

    public static void main(String[] args) {
        SpringApplication.run(FleetApplication.class, args);
    }
}
