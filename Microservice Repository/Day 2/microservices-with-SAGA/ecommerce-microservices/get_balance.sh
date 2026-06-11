#!/usr/bin/env bash
set -euo pipefail

usage() {
  cat <<EOF
Usage: $0 USER_ID [HOST] [PORT]

Arguments:
  USER_ID   (required) user id to query, e.g. user1
  HOST      (optional) host where payment service runs (default: localhost)
  PORT      (optional) port of the payment service (default: 8090)

Example:
  $0 user1
  $0 alice payment-service 8084
EOF
  exit 1
}

if [ "${1:-}" = "" ]; then
  usage
fi

USER_ID="$1"
HOST="${2:-localhost}"
PORT="${3:-8084}"

URL="http://${HOST}:${PORT}/payments/${USER_ID}/balance"

# Show response headers, body and HTTP status code
curl -s -i -w '\nHTTP_STATUS: %{http_code}\n' "${URL}"

