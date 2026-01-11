-- V1__create_positions_table.sql
-- Tabela para armazenar posições sincronizadas do Traccar

CREATE TABLE IF NOT EXISTS positions (
    id              UUID PRIMARY KEY,
    device_id       BIGINT NOT NULL,
    latitude        DOUBLE PRECISION NOT NULL,
    longitude       DOUBLE PRECISION NOT NULL,
    occurred_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Índice para busca por device e período
    CONSTRAINT uk_positions_device_time_coord
        UNIQUE (device_id, occurred_at, latitude, longitude)
);

-- Índices para performance
CREATE INDEX IF NOT EXISTS idx_positions_device_id ON positions(device_id);
CREATE INDEX IF NOT EXISTS idx_positions_device_occurred ON positions(device_id, occurred_at);

-- Comentários
COMMENT ON TABLE positions IS 'Posições GPS sincronizadas do Traccar';
COMMENT ON COLUMN positions.device_id IS 'ID do device no Traccar';
COMMENT ON COLUMN positions.latitude IS 'Latitude em graus decimais';
COMMENT ON COLUMN positions.longitude IS 'Longitude em graus decimais';
COMMENT ON COLUMN positions.occurred_at IS 'Timestamp quando a posição foi registrada pelo GPS';
COMMENT ON COLUMN positions.created_at IS 'Timestamp de criação do registro no banco';
