#!/bin/bash
set -e

/opt/mssql/bin/sqlservr &
sqlserver_pid=$!

cleanup() {
  if kill -0 "$sqlserver_pid" 2>/dev/null; then
    kill "$sqlserver_pid"
    wait "$sqlserver_pid"
  fi
}

trap cleanup SIGINT SIGTERM

echo "Waiting for SQL Server to accept connections..."
for i in {1..60}; do
  if /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa -P "${MSSQL_SA_PASSWORD}" -C -Q "SELECT 1" >/dev/null 2>&1; then
    break
  fi
  sleep 2
done

db_name="${DB_NAME:-XinNghiPhep}"
echo "Ensuring database ${db_name} exists..."
/opt/mssql-tools18/bin/sqlcmd \
  -S localhost \
  -U sa \
  -P "${MSSQL_SA_PASSWORD}" \
  -C \
  -Q "IF DB_ID(N'${db_name}') IS NULL CREATE DATABASE [${db_name}];"

wait "$sqlserver_pid"
