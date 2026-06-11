#!/usr/bin/env bash
set -euo pipefail

usage() {
  cat <<EOF
Usage: $0 [FAIL_PAYMENT] [FAIL_INVENTORY]

Both parameters are optional and default to false. Accepted truthy values: true, 1, yes, y (case-insensitive).

Example:
  $0            # neither fails (both false)
  $0 true       # failPayment=true, failInventory=false
  $0 true true  # failPayment=true, failInventory=true
  $0 false true # failPayment=false, failInventory=true
EOF
  exit 1
}

if [[ "${1:-}" == "-h" || "${1:-}" == "--help" ]]; then
  usage
fi

FAIL_PAYMENT_RAW="${1:-false}"
FAIL_INVENTORY_RAW="${2:-false}"

to_bool() {
  local v="${1,,}"
  case "$v" in
    true|1|yes|y) echo "true" ;;
    *) echo "false" ;;
  esac
}

FAIL_PAYMENT="$(to_bool "$FAIL_PAYMENT_RAW")"
FAIL_INVENTORY="$(to_bool "$FAIL_INVENTORY_RAW")"

URL="http://localhost:8090/2pc/order?failPayment=${FAIL_PAYMENT}&failInventory=${FAIL_INVENTORY}"

# payload can be customized here if you want
PAYLOAD='{"userId":"u1","productId":"IPHONE-16","quantity":2,"amount":100}'

curl -s -i -X POST \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/json' \
  -d "${PAYLOAD}" \
  "${URL}" \
  -w '\nHTTP_STATUS: %{http_code}\n' > ~/Desktop/tpc_response_full.txt

echo "Request sent to ${URL}. Response saved to ~/Desktop/tpc_response_full.txt"

