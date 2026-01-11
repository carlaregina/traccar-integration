package com.fleet.bootstrap.config;

import com.fleet.application.usecase.CreateDeviceUseCase;
import com.fleet.application.usecase.GetPositionsUseCase;
import com.fleet.application.usecase.SyncPositionsUseCase;
import com.fleet.domain.position.PositionRepository;
import com.fleet.domain.traccar.TraccarGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração de beans para wiring dos use cases.
 */
@Configuration
public class BeanConfig {

    @Bean
    public CreateDeviceUseCase createDeviceUseCase(TraccarGateway traccarGateway) {
        return new CreateDeviceUseCase(traccarGateway);
    }

    @Bean
    public SyncPositionsUseCase syncPositionsUseCase(
            TraccarGateway traccarGateway,
            PositionRepository positionRepository) {
        return new SyncPositionsUseCase(traccarGateway, positionRepository);
    }

    @Bean
    public GetPositionsUseCase getPositionsUseCase(PositionRepository positionRepository) {
        return new GetPositionsUseCase(positionRepository);
    }
}
