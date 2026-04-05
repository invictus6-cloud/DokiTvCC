@echo off
echo ========================================
echo   DokiTV 监控服务启动脚本
echo ========================================
echo.

REM 检查 tianmu-net 网络是否存在
docker network ls | findstr "tianmu-net" >nul
if %errorlevel% neq 0 (
    echo 创建 tianmu-net 网络...
    docker network create tianmu-net
)

echo.
echo [1/2] 启动基础服务 (MySQL, Redis, ES, MinIO, RocketMQ)...
docker-compose up -d

echo.
echo [2/2] 启动监控服务 (Prometheus, Grafana, Loki, Exporters)...
docker-compose -f docker-compose-observability.yml up -d

echo.
echo ========================================
echo   服务启动完成！
echo ========================================
echo.
echo 访问地址:
echo   - DokiTV App:    http://localhost:8101/api/actuator/health
echo   - Prometheus:    http://localhost:9090
echo   - Grafana:       http://localhost:3000  (admin/admin)
echo   - Loki:          http://localhost:3100
echo   - cAdvisor:      http://localhost:8080
echo.
echo 等待服务就绪后，可访问以下指标端点:
echo   - Redis:         http://localhost:9121/metrics
echo   - MySQL:         http://localhost:9104/metrics
echo   - Node:          http://localhost:9100/metrics
echo   - RocketMQ:      http://localhost:9102/metrics
echo.
pause
