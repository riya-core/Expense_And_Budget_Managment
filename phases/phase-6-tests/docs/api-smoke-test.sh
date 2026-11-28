#!/usr/bin/env bash
# End-to-end smoke test for Person 2's endpoints (standalone profile, HTTP Basic).
# Usage: bash api-smoke-test.sh          (app must be running on :8080)
B=http://localhost:8080
A="-u demo@demo.com:demo123"
M=$(date +%-m); Y=$(date +%Y); D=$(date +%F)

echo "== create budget Food (id 5) limit 5000 for $M/$Y"
curl -s $A -H 'Content-Type: application/json' -X POST $B/api/budgets \
     -d "{\"categoryId\":5,\"month\":$M,\"year\":$Y,\"limitAmount\":5000}"; echo
echo "== duplicate should be 409"
curl -s -o /dev/null -w "%{http_code}\n" $A -H 'Content-Type: application/json' -X POST $B/api/budgets \
     -d "{\"categoryId\":5,\"month\":$M,\"year\":$Y,\"limitAmount\":5000}"
echo "== list budgets"; curl -s $A "$B/api/budgets?month=$M&year=$Y"; echo
echo "== add expense 1500 on Food (pushes past 100%)"
curl -s $A -H 'Content-Type: application/json' -X POST $B/api/transactions \
     -d "{\"categoryId\":5,\"type\":\"EXPENSE\",\"amount\":1500,\"description\":\"Smoke test\",\"date\":\"$D\"}"; echo
echo "== alerts"; curl -s $A $B/api/alerts; echo
echo "== unread count"; curl -s $A $B/api/alerts/unread-count; echo
echo "== summary monthly"; curl -s $A "$B/api/summary/monthly?month=$M&year=$Y"; echo
echo "== summary by-category"; curl -s $A "$B/api/summary/by-category?month=$M&year=$Y"; echo
echo "== summary trend"; curl -s $A "$B/api/summary/trend?months=6"; echo
for f in pdf xlsx csv; do
  curl -s $A -o "report.$f" -D - "$B/api/reports/monthly?month=$M&year=$Y&format=$f" | grep -i -E "HTTP|content-disposition|content-type"
  ls -l "report.$f"
done
echo "== bad format should be 400"
curl -s -o /dev/null -w "%{http_code}\n" $A "$B/api/reports/monthly?format=docx"
echo "== no auth should be 401"
curl -s -o /dev/null -w "%{http_code}\n" $B/api/budgets
