#!/usr/bin/env bash
###############################################################################
# run-all.sh — Daya FabricFlow ERP quick-run helper
# Starts PostgreSQL (Docker), Spring Boot backend, and Vite frontend together.
#
# Usage: chmod +x run-all.sh && ./run-all.sh
#        Press Ctrl+C to stop all services.
###############################################################################
set -uo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$ROOT_DIR/backend"
FRONTEND_DIR="$ROOT_DIR/frontend"

SPRING_PROFILE="${SPRING_PROFILE:-local}"
SERVER_PORT="${SERVER_PORT:-8080}"
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-fabricflow}"
DB_USER="${DB_USER:-fabricflow}"
DB_PASSWORD="${DB_PASSWORD:-fabricflow_dev}"
JWT_SECRET="${JWT_SECRET:-DayaFabricFlowEnterpriseSecretKeyForJwtSigning2026UltraSecure512Bits!}"

C_RESET='\033[0m'
C_RED='\033[0;31m'
C_GREEN='\033[0;32m'
C_YELLOW='\033[1;33m'
C_CYAN='\033[0;36m'

info()  { printf '%b[INFO]%b  %s\n' "$C_CYAN" "$C_RESET" "$*"; }
ok()    { printf '%b[OK]%b   %s\n' "$C_GREEN" "$C_RESET" "$*"; }
warn()  { printf '%b[WARN]%b %s\n' "$C_YELLOW" "$C_RESET" "$*"; }
error() { printf '%b[ERR]%b  %s\n' "$C_RED" "$C_RESET" "$*" >&2; }

BACKEND_PID=""
FRONTEND_PID=""

cleanup() {
  info "Shutting down services..."
  for pid_var in BACKEND_PID FRONTEND_PID; do
    eval "pid=\$${pid_var}"
    if [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null; then
      kill "$pid" 2>/dev/null || true
    fi
  done
  sleep 2
  for pid_var in BACKEND_PID FRONTEND_PID; do
    eval "pid=\$${pid_var}"
    if [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null; then
      kill -9 "$pid" 2>/dev/null || true
    fi
  done
}

handle_exit() {
  cleanup
  exit 0
}

trap handle_exit EXIT
trap 'handle_exit' INT TERM

wait_for_port() {
  local host="$1" port="$2" name="$3" max_wait="${4:-60}"
  info "Waiting for $name ($host:$port) to become ready..."
  local waited=0
  while ! (exec 3<>/dev/tcp/"$host"/"$port") 2>/dev/null; do
    if [ "$waited" -ge "$max_wait" ]; then error "$name did not become ready within ${max_wait}s"; return 1; fi
    sleep 2
    waited=$((waited + 2))
  done
  ok "$name is ready ($host:$port)"
  exec 3<&- 3>&-
}

ensure_postgres() {
  if ! docker ps --format '{{.Names}}' 2>/dev/null | grep -q '^fabricflow-postgres$'; then
    info "PostgreSQL container not running — starting docker-compose..."
    (cd "$ROOT_DIR" && docker compose up -d postgres 2>&1) || warn "docker compose failed — assuming external PostgreSQL at $DB_HOST:$DB_PORT"
  else
    ok "PostgreSQL container already running."
  fi
  wait_for_port "$DB_HOST" "$DB_PORT" "PostgreSQL" 60
}

start_backend() {
  cd "$BACKEND_DIR" || exit 1
  local jar_path="$BACKEND_DIR/target/fabricflow-erp-1.0.0.jar"
  if [ -f "$jar_path" ]; then
    info "Starting backend from existing jar: $jar_path"
  else
    info "No prebuilt jar found — building backend with Maven..."
    mvn -q -DskipTests package || { error "Maven build failed"; return 1; }
  fi
  java -jar "$jar_path" \
    --spring.profiles.active="$SPRING_PROFILE" \
    --server.port="$SERVER_PORT" \
    --spring.datasource.url="jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}" \
    --spring.datasource.username="$DB_USER" \
    --spring.datasource.password="$DB_PASSWORD" \
    > "$ROOT_DIR/backend.log" 2>&1 &
  BACKEND_PID=$!
  ok "Backend started (PID $BACKEND_PID)"
}

start_frontend() {
  cd "$FRONTEND_DIR" || exit 1
  info "Installing frontend dependencies..."
  npm ci > "$ROOT_DIR/frontend-install.log" 2>&1 || npm install > "$ROOT_DIR/frontend-install.log" 2>&1
  info "Starting frontend dev server..."
  npm run dev > "$ROOT_DIR/frontend.log" 2>&1 &
  FRONTEND_PID=$!
  ok "Frontend started (PID $FRONTEND_PID)"
}

main() {
  echo "=================================================="
  echo "  Daya FabricFlow ERP — quick run helper"
  echo "=================================================="
  info "Root directory: $ROOT_DIR"
  echo ""
  ensure_postgres || return 1
  echo ""
  start_backend || return 1
  echo ""
  start_frontend || return 1
  echo ""
  ok "All services are up!"
  echo "--------------------------------------------------"
  echo "  Frontend : http://localhost:5173"
  echo "  Backend  : http://localhost:$SERVER_PORT"
  echo "  DB       : $DB_HOST:$DB_PORT ($DB_NAME)"
  echo "--------------------------------------------------"
  echo "Logs: backend.log, frontend.log, frontend-install.log"
  echo "Press Ctrl+C to stop all services."
  echo ""
  # Wait indefinitely until trap fires (Ctrl+C)
  while true; do
    sleep 60
  done
}

main "$@"
#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

#!/bin/bash
# Auto-generated script for commit history
echo "Daya FabricFlow ERP"

