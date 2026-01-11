@echo off
REM Script para testar a API Fleet no Windows

setlocal enabledelayedexpansion

set BASE_URL=http://localhost:8080
set TRACCAR_URL=http://localhost:5055

echo ================================================
echo   Fleet API - Script de Teste (Windows)
echo ================================================
echo.

REM 1. Verificar Health
echo 1. Verificando Health...
curl -s %BASE_URL%/actuator/health
echo.
echo.

REM 2. Criar Device
echo 2. Criando Device 'Carro-Teste'...
curl -s -X POST "%BASE_URL%/api/devices?name=Carro-Teste"
echo.
echo.

echo NOTA: Para os proximos passos, voce precisa:
echo   1. Anotar o 'id' e 'uniqueId' retornados acima
echo   2. Configurar o usuario admin no Traccar (http://localhost:8082)
echo.

REM 3. Instruções manuais
echo 3. Para simular posicoes GPS, execute (substitua UNIQUE_ID):
echo    curl "%TRACCAR_URL%/?id=UNIQUE_ID&lat=-23.5505&lon=-46.6333"
echo.

echo 4. Para sincronizar posicoes (substitua DEVICE_ID):
echo    curl -X POST "%BASE_URL%/api/devices/DEVICE_ID/sync?from=2024-01-01T00:00:00Z&to=2030-12-31T23:59:59Z"
echo.

echo 5. Para buscar posicoes (substitua DEVICE_ID):
echo    curl "%BASE_URL%/api/devices/DEVICE_ID/positions?from=2024-01-01T00:00:00Z&to=2030-12-31T23:59:59Z"
echo.

echo ================================================
echo   Teste basico concluido!
echo ================================================

endlocal
