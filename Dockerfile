# Build stage
FROM gradle:8.5-jdk21-alpine AS builder

WORKDIR /app

# Copiar arquivos de configuração do Gradle primeiro (cache de dependências)
COPY settings.gradle.kts build.gradle.kts gradle.properties ./
COPY domain/build.gradle.kts domain/
COPY application/build.gradle.kts application/
COPY adapters/web/build.gradle.kts adapters/web/
COPY adapters/traccar/build.gradle.kts adapters/traccar/
COPY adapters/persistence/build.gradle.kts adapters/persistence/
COPY bootstrap/build.gradle.kts bootstrap/

# Download das dependências (cached)
RUN gradle dependencies --no-daemon || true

# Copiar código fonte
COPY domain/src domain/src
COPY application/src application/src
COPY adapters/web/src adapters/web/src
COPY adapters/traccar/src adapters/traccar/src
COPY adapters/persistence/src adapters/persistence/src
COPY bootstrap/src bootstrap/src

# Build
RUN gradle :bootstrap:bootJar --no-daemon -x test

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Criar usuário não-root
RUN addgroup -g 1001 fleet && \
    adduser -u 1001 -G fleet -s /bin/sh -D fleet

# Copiar JAR
COPY --from=builder /app/bootstrap/build/libs/fleet-api.jar app.jar

# Ajustar permissões
RUN chown -R fleet:fleet /app

USER fleet

# Configurar JVM
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
    CMD wget -q --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
