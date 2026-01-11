# Fleet API - Integração Traccar

POC de API em Java 21 + Spring Boot 3 que integra com Traccar (rastreamento GPS) seguindo Clean Architecture / Hexagonal.

## Arquitetura

```
┌─────────────────────────────────────────────────────────────────┐
│                        BOOTSTRAP                                 │
│                  (Spring Boot Application)                       │
├─────────────────────────────────────────────────────────────────┤
│                         ADAPTERS                                 │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐   │
│  │   :web       │  │  :traccar    │  │    :persistence      │   │
│  │ Controllers  │  │ HTTP Client  │  │    JPA/Flyway        │   │
│  └──────────────┘  └──────────────┘  └──────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│                       APPLICATION                                │
│                      (Use Cases)                                 │
├─────────────────────────────────────────────────────────────────┤
│                         DOMAIN                                   │
│               (Entidades, VOs, Ports - Java Puro)               │
└─────────────────────────────────────────────────────────────────┘
```

### Regra de Dependências

- **domain**: Java puro, sem dependências de framework
- **application**: Depende apenas de domain
- **adapters**: Dependem de application + domain
- **bootstrap**: Compõe todos os módulos

## Pré-requisitos

- Docker e Docker Compose
- Java 21 (para desenvolvimento local)
- Gradle 8.5+ (ou use o wrapper)

## Quick Start

### 1. Subir todo o ambiente com Docker

```bash
cd traccar-integration

# Subir todos os containers
docker-compose up -d

# Verificar logs
docker-compose logs -f fleet-api
```

Aguarde até ver no log:
```
Started FleetApplication in X seconds
```

### 2. Configurar usuário admin no Traccar

Acesse http://localhost:8082 e crie o usuário admin:
- **Email**: admin
- **Password**: admin

> **IMPORTANTE**: O Traccar precisa ter um usuário criado antes de usar a API. Na primeira vez, acesse a UI web para criar.

### 3. Testar a API

#### Verificar health
```bash
curl http://localhost:8080/actuator/health
```

Resposta esperada:
```json
{"status":"UP"}
```

#### Criar um Device
```bash
curl -X POST "http://localhost:8080/api/devices?name=Carro-01"
```

Resposta:
```json
{
  "id": 1,
  "name": "Carro-01",
  "uniqueId": "carro01-1704067200000"
}
```

> Guarde o `id` retornado para os próximos comandos.

#### Simular posições no Traccar (via Osmand protocol)

Para gerar posições de teste, use o protocolo Osmand (porta 5055):

```bash
# Simular uma posição GPS
curl "http://localhost:5055/?id=carro01-1704067200000&lat=-23.5505&lon=-46.6333&timestamp=1704067200"

# Simular mais posições (altere lat/lon/timestamp)
curl "http://localhost:5055/?id=carro01-1704067200000&lat=-23.5510&lon=-46.6340&timestamp=1704070800"
curl "http://localhost:5055/?id=carro01-1704067200000&lat=-23.5520&lon=-46.6350&timestamp=1704074400"
```

#### Sincronizar posições do Traccar para o banco local

```bash
# Substitua {deviceId} pelo ID retornado na criação
curl -X POST "http://localhost:8080/api/devices/1/sync?from=2024-01-01T00:00:00Z&to=2024-12-31T23:59:59Z"
```

Resposta:
```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "deviceId": 1,
    "latitude": -23.5505,
    "longitude": -46.6333,
    "occurredAt": "2024-01-01T00:00:00Z"
  }
]
```

#### Buscar posições do banco local

```bash
curl "http://localhost:8080/api/devices/1/positions?from=2024-01-01T00:00:00Z&to=2024-12-31T23:59:59Z"
```

## Desenvolvimento Local

### Build

```bash
# Build completo
./gradlew build

# Apenas compilar
./gradlew assemble

# Rodar testes
./gradlew test
```

### Rodar localmente (sem Docker para a API)

1. Subir apenas os bancos e Traccar:
```bash
docker-compose up -d postgres-api postgres-traccar traccar redis
```

2. Rodar a aplicação:
```bash
./gradlew :bootstrap:bootRun --args='--spring.profiles.active=local'
```

## Endpoints da API

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/actuator/health` | Health check |
| POST | `/api/devices?name={name}` | Cria device no Traccar |
| POST | `/api/devices/{id}/sync?from={ISO}&to={ISO}` | Sincroniza posições do Traccar |
| GET | `/api/devices/{id}/positions?from={ISO}&to={ISO}` | Busca posições do banco local |

## Estrutura de Diretórios

```
traccar-integration/
├── domain/                    # Entidades, VOs, Ports (Java puro)
├── application/               # Use cases
├── adapters/
│   ├── web/                   # Controllers REST
│   ├── traccar/               # Client HTTP Traccar
│   └── persistence/           # JPA + Flyway
├── bootstrap/                 # Spring Boot application
├── traccar-config/            # Configuração do Traccar
├── docker-compose.yml
├── Dockerfile
└── README.md
```

## Configuração

### Variáveis de Ambiente

| Variável | Default | Descrição |
|----------|---------|-----------|
| `DB_HOST` | localhost | Host do PostgreSQL |
| `DB_PORT` | 5433 | Porta do PostgreSQL |
| `DB_NAME` | fleetdb | Nome do banco |
| `DB_USER` | fleet | Usuário do banco |
| `DB_PASSWORD` | fleet123 | Senha do banco |
| `TRACCAR_URL` | http://localhost:8082/api | URL da API Traccar |
| `TRACCAR_USER` | admin | Usuário Traccar |
| `TRACCAR_PASSWORD` | admin | Senha Traccar |

## Observabilidade

### Logs

- **Local**: Formato texto com correlation ID
- **Docker**: JSON estruturado (logstash)

Exemplo de log:
```
2024-01-01 12:00:00.000 [http-nio-8080-exec-1] [abc-123] INFO  DeviceController - Creating device with name: Carro-01
```

### Métricas

Disponíveis em `/actuator/metrics` (quando habilitado).

## Notas para Produção

### Segurança (TODO)

A POC não implementa autenticação. Para produção, implementar:

1. **JWT Authentication**
2. **Rate Limiting**
3. **CORS restritivo**
4. **HTTPS**

Ver `WebConfig.java` para pontos de extensão.

### Mapeamento de Device IDs

Na POC, usamos o ID numérico do Traccar diretamente. Em produção:

1. Criar tabela de mapeamento `domain_device_id <-> traccar_device_id`
2. Usar UUID próprio como `domainDeviceId`
3. Adicionar lógica de lookup no adapter

### Sincronização de Posições

A POC usa sincronização manual via endpoint. Para produção:

1. Implementar job schedulado (Quartz/Spring Scheduler)
2. Usar Redis para controle de execução distribuída
3. Implementar WebSocket do Traccar para real-time

## Troubleshooting

### Traccar não conecta ao PostgreSQL

Verifique se o banco está healthy:
```bash
docker-compose ps
docker-compose logs postgres-traccar
```

### API retorna 503 Service Unavailable

Traccar ainda não está pronto:
```bash
docker-compose logs traccar
# Aguarde o startup completo
```

### Erro de autenticação no Traccar

Certifique-se de criar o usuário admin na UI web (http://localhost:8082) antes de usar a API.

## Licença

MIT
