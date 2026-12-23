# Inventory & Order Reconciliation Service (Java)

A clean, dependency-free Java reference service modeled on high-volume textile trading operations (100+ SKUs, 50+ daily orders). Uses **synthetic/anonymized sample CSV fixtures** to validate order intake, detect stock mismatches, enforce idempotent order IDs, and generate an auditable reconciliation summary.

## Features
- **Schema & Input Validation:** Flags negative quantities, missing SKUs, or malformed rows before updating stock.
- **Idempotency:** Prevents duplicate `order_id` entries from double-deducting inventory.
- **Reconciliation Report:** Outputs fulfilled orders, rejected orders with reasons, and updated SKU balances.

## Quickstart
```bash
javac -d out src/com/reconciliation/*.java
java -cp out com.reconciliation.ReconciliationApp
```
