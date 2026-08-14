#!/bin/bash
# ─────────────────────────────────────────────────────────────────────────────
# run-tests.sh — One-click test runner for Restful Booker API Automation
#
# Usage:
#   chmod +x run-tests.sh     (first time only — make it executable)
#   ./run-tests.sh            (run all tests)
#   ./run-tests.sh report     (run tests + open Allure report)
# ─────────────────────────────────────────────────────────────────────────────

set -e  # Exit immediately on any error

echo "============================================"
echo "  Restful Booker API Automation Framework   "
echo "============================================"
echo ""

# Verify Java is available
if ! command -v java &> /dev/null; then
  echo "[ERROR] Java is not installed or not on PATH."
  echo "        Please install Java 11+ and try again."
  exit 1
fi

JAVA_VER=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
echo "[INFO]  Java version detected: $JAVA_VER"

if [ "$JAVA_VER" -lt 11 ]; then
  echo "[ERROR] Java 11 or higher is required. Found: $JAVA_VER"
  exit 1
fi

echo "[INFO]  Running test suite..."
echo ""

# Use the Maven Wrapper (no Maven installation required)
./mvnw clean test

echo ""
echo "============================================"
echo "  All tests completed!"
echo "============================================"

# Optional: open Allure report
if [ "$1" = "report" ]; then
  echo "[INFO]  Opening Allure report..."
  ./mvnw allure:serve
fi
