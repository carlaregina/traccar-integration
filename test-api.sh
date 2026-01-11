#!/bin/bash
# Script para testar a API Fleet

set -e

BASE_URL="${BASE_URL:-http://localhost:8080}"
TRACCAR_URL="${TRACCAR_URL:-http://localhost:5055}"

echo "================================================"
echo "  Fleet API - Script de Teste"
echo "================================================"
echo ""

# Função para aguardar serviço
wait_for_service() {
    local url=$1
    local name=$2
    local max_attempts=30
    local attempt=1

    echo "Aguardando $name..."
    while [ $attempt -le $max_attempts ]; do
        if curl -s "$url" > /dev/null 2>&1; then
            echo "$name está pronto!"
            return 0
        fi
        echo "  Tentativa $attempt/$max_attempts..."
        sleep 2
        ((attempt++))
    done
    echo "ERRO: $name não respondeu após $max_attempts tentativas"
    exit 1
}

# 1. Verificar Health
echo ""
echo "1. Verificando Health..."
wait_for_service "$BASE_URL/actuator/health" "Fleet API"
curl -s "$BASE_URL/actuator/health" | python3 -m json.tool 2>/dev/null || curl -s "$BASE_URL/actuator/health"
echo ""

# 2. Criar Device
echo ""
echo "2. Criando Device 'Carro-Teste'..."
DEVICE_RESPONSE=$(curl -s -X POST "$BASE_URL/api/devices?name=Carro-Teste")
echo "$DEVICE_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$DEVICE_RESPONSE"

# Extrair ID e uniqueId
DEVICE_ID=$(echo "$DEVICE_RESPONSE" | grep -o '"id":[0-9]*' | cut -d':' -f2)
UNIQUE_ID=$(echo "$DEVICE_RESPONSE" | grep -o '"uniqueId":"[^"]*"' | cut -d'"' -f4)

if [ -z "$DEVICE_ID" ]; then
    echo "ERRO: Não foi possível extrair o ID do device"
    exit 1
fi

echo ""
echo "Device criado com ID: $DEVICE_ID"
echo "UniqueId: $UNIQUE_ID"

# 3. Simular posições via Osmand
echo ""
echo "3. Simulando posições GPS via Osmand protocol..."

# Posição 1 - São Paulo
TIMESTAMP1=$(date -u +%s 2>/dev/null || date +%s)
curl -s "$TRACCAR_URL/?id=$UNIQUE_ID&lat=-23.5505&lon=-46.6333&timestamp=$TIMESTAMP1" > /dev/null
echo "  Posição 1: lat=-23.5505, lon=-46.6333"
sleep 1

# Posição 2 - Movimento
TIMESTAMP2=$((TIMESTAMP1 + 300))
curl -s "$TRACCAR_URL/?id=$UNIQUE_ID&lat=-23.5510&lon=-46.6340&timestamp=$TIMESTAMP2" > /dev/null
echo "  Posição 2: lat=-23.5510, lon=-46.6340"
sleep 1

# Posição 3 - Mais movimento
TIMESTAMP3=$((TIMESTAMP1 + 600))
curl -s "$TRACCAR_URL/?id=$UNIQUE_ID&lat=-23.5520&lon=-46.6350&timestamp=$TIMESTAMP3" > /dev/null
echo "  Posição 3: lat=-23.5520, lon=-46.6350"

echo ""
echo "Posições simuladas com sucesso!"

# 4. Aguardar processamento do Traccar
echo ""
echo "4. Aguardando processamento do Traccar (5s)..."
sleep 5

# 5. Sincronizar posições
echo ""
echo "5. Sincronizando posições do Traccar para o banco local..."
FROM_DATE=$(date -u -d "1 hour ago" +%Y-%m-%dT%H:%M:%SZ 2>/dev/null || date -u -v-1H +%Y-%m-%dT%H:%M:%SZ 2>/dev/null || echo "2024-01-01T00:00:00Z")
TO_DATE=$(date -u -d "1 hour" +%Y-%m-%dT%H:%M:%SZ 2>/dev/null || date -u -v+1H +%Y-%m-%dT%H:%M:%SZ 2>/dev/null || echo "2030-12-31T23:59:59Z")

SYNC_RESPONSE=$(curl -s -X POST "$BASE_URL/api/devices/$DEVICE_ID/sync?from=$FROM_DATE&to=$TO_DATE")
echo "$SYNC_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$SYNC_RESPONSE"

# 6. Buscar posições do banco
echo ""
echo "6. Buscando posições do banco local..."
POSITIONS=$(curl -s "$BASE_URL/api/devices/$DEVICE_ID/positions?from=$FROM_DATE&to=$TO_DATE")
echo "$POSITIONS" | python3 -m json.tool 2>/dev/null || echo "$POSITIONS"

echo ""
echo "================================================"
echo "  Teste concluído!"
echo "================================================"
echo ""
echo "Resumo:"
echo "  - Device ID: $DEVICE_ID"
echo "  - Unique ID: $UNIQUE_ID"
echo "  - Endpoints testados: health, create device, sync, get positions"
echo ""
