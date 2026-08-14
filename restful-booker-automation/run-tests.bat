@echo off
REM ─────────────────────────────────────────────────────────────────────────────
REM run-tests.bat — One-click test runner for Windows
REM
REM Usage:
REM   Double-click run-tests.bat   OR
REM   run-tests.bat                (run all tests)
REM   run-tests.bat report         (run tests + open Allure report)
REM ─────────────────────────────────────────────────────────────────────────────

echo ============================================
echo   Restful Booker API Automation Framework
echo ============================================
echo.

REM Check Java
java -version >nul 2>&1
IF ERRORLEVEL 1 (
    echo [ERROR] Java is not installed or not on PATH.
    echo         Please install Java 11+ and try again.
    pause
    exit /b 1
)

echo [INFO]  Running test suite...
echo.

mvnw.cmd clean test

echo.
echo ============================================
echo   All tests completed!
echo ============================================

IF "%1"=="report" (
    echo [INFO]  Opening Allure report...
    mvnw.cmd allure:serve
)

pause
