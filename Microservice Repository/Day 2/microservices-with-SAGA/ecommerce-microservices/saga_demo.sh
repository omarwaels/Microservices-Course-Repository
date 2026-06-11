#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
# Saga Pattern Demo Script
# Run this after all services are up (docker compose up or local mvn run)
# ─────────────────────────────────────────────────────────────────────────────

SAGA_URL="http://localhost:8091/saga/order"
HEADER='-H Content-Type: application/json'

echo "======================================================"
echo "  SAGA PATTERN DEMO"
echo "======================================================"

echo ""
echo "--- 1. Happy Path (inventory + payment both succeed) ---"
curl -s -X POST "$SAGA_URL" \
     -H 'Content-Type: application/json' \
     -d '{"userId":"u1","productId":"p42","quantity":2,"amount":59.99,"failInventory":false,"failPayment":false}' | jq .

echo ""
echo "--- 2. Inventory Fails (step 1 fails, nothing to compensate) ---"
curl -s -X POST "$SAGA_URL" \
     -H 'Content-Type: application/json' \
     -d '{"userId":"u1","productId":"p42","quantity":2,"amount":59.99,"failInventory":true,"failPayment":false}' | jq .

echo ""
echo "--- 3. Payment Fails (step 2 fails, compensation releases inventory) ---"
curl -s -X POST "$SAGA_URL" \
     -H 'Content-Type: application/json' \
     -d '{"userId":"u1","productId":"p42","quantity":2,"amount":59.99,"failInventory":false,"failPayment":true}' | jq .

echo ""
echo "--- Check account balance ---"
curl -s http://localhost:8093/saga/payment/u1/balance | jq .
