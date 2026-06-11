#!/usr/bin/env bash
set -euo pipefail

usage() {
  cat <<EOF
Usage: $0 USER_ID [HOST] [PORT]

Arguments:
  USER_ID   (required) user id to query, e.g. u1
  HOST      (optional) host where payment service runs (default: localhost)
  PORT      (optional) port of the payment service (default: 8093)
             Use port 8080 to route via the API Gateway instead.

Example:
  $0 u1
  $0 u1 localhost 8093   # direct to payment service
  $0 u1 localhost 8080   # via API Gateway
EOF
  exit 1
}

if [ "${1:-}" = "" ]; then
  usage
fi

USER_ID="$1"
HOST="${2:-localhost}"
PORT="${3:-8093}"

# Direct path:  /saga/payment/{userId}/balance  (payment-service, port 8093)
# Gateway path: /api/saga/payment/{userId}/balance  (api-gateway, port 8080)
if [ "${PORT}" = "8080" ]; then
  URL="http://${HOST}:${PORT}/api/saga/payment/${USER_ID}/balance"
else
  URL="http://${HOST}:${PORT}/saga/payment/${USER_ID}/balance"
fi

# Show response headers, body and HTTP status code
curl -s -i -w '\nHTTP_STATUS: %{http_code}\n' "${URL}"

