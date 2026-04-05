@echo off
echo ========================================
echo   DokiTV 监控服务停止脚本
echo ========================================
echo.

echo [1/2] 停止监控服务...
docker-compose -f docker-compose-observability.yml down

echo.
echo [2/2] 停止基础服务...
docker-compose down

echo.
echo ========================================
echo   所有服务已停止
echo ========================================
pause
