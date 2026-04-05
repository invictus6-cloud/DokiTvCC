@echo off
echo Testing DokiTV application...

REM Test health endpoint
echo Testing health endpoint...
curl -s "http://localhost:8101/api/actuator/health" | findstr "UP" >nul
if %errorlevel% neq 0 (
    echo ERROR: Health check failed
    exit /b 1
)
echo Health check passed

REM Test Prometheus metrics
echo Testing Prometheus metrics...
curl -s "http://localhost:8101/api/actuator/prometheus" | findstr "dokitv_danmaku" >nul
if %errorlevel% neq 0 (
    echo ERROR: Prometheus metrics not found
    exit /b 1
)
echo Prometheus metrics check passed

REM Test load test status
echo Testing load test status...
curl -s "http://localhost:8101/api/loadtest/status" | findstr "ready" >nul
if %errorlevel% neq 0 (
    echo ERROR: Load test status check failed
    exit /b 1
)
echo Load test status check passed

echo All tests passed!
exit /b 0