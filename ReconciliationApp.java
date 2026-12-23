package com.reconciliation;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class ReconciliationApp {

    static class StockItem {
        final String sku;
        final String name;
        int availableQty;
        final int reorderLevel;

        StockItem(String sku, String name, int availableQty, int reorderLevel) {
            this.sku = sku;
            this.name = name;
            this.availableQty = availableQty;
            this.reorderLevel = reorderLevel;
        }
    }

    public static void main(String[] args) throws IOException {
        Map<String, StockItem> inventory = loadInventory("data/inventory_sample.csv");
        Set<String> processedOrderIds = new HashSet<>();
        List<String> fulfilled = new ArrayList<>();
        List<String> rejected = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader("data/orders_sample.csv"))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 4) {
                    rejected.add("MALFORMED_ROW: " + line);
                    continue;
                }
                String orderId = parts[0].trim();
                String sku = parts[1].trim();
                int qty;
                try {
                    qty = Integer.parseInt(parts[2].trim());
                } catch (NumberFormatException e) {
                    rejected.add(orderId + " -> INVALID_QTY");
                    continue;
                }

                if (processedOrderIds.contains(orderId)) {
                    rejected.add(orderId + " -> DUPLICATE_ORDER_ID");
                    continue;
                }
                if (qty <= 0) {
                    rejected.add(orderId + " -> NON_POSITIVE_QTY (" + qty + ")");
                    continue;
                }
                StockItem item = inventory.get(sku);
                if (item == null) {
                    rejected.add(orderId + " -> UNKNOWN_SKU (" + sku + ")");
                    continue;
                }
                if (item.availableQty < qty) {
                    rejected.add(orderId + " -> INSUFFICIENT_STOCK (req=" + qty + ", avail=" + item.availableQty + ")");
                    continue;
                }

                item.availableQty -= qty;
                processedOrderIds.add(orderId);
                fulfilled.add(orderId + " | " + sku + " | qty=" + qty + " | remaining=" + item.availableQty);
            }
        }

        System.out.println("=== FULFILLED ORDERS ===");
        fulfilled.forEach(System.out::println);

        System.out.println("\n=== REJECTED / FLAGGED ORDERS ===");
        rejected.forEach(System.out::println);

        System.out.println("\n=== UPDATED INVENTORY & REORDER ALERTS ===");
        for (StockItem item : inventory.values()) {
            String flag = item.availableQty <= item.reorderLevel ? " [REORDER]" : "";
            System.out.printf("%s (%s): %d units%s%n", item.sku, item.name, item.availableQty, flag);
        }
    }

    private static Map<String, StockItem> loadInventory(String path) throws IOException {
        Map<String, StockItem> map = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                String sku = parts[0].trim();
                map.put(sku, new StockItem(
                    sku,
                    parts[1].trim(),
                    Integer.parseInt(parts[2].trim()),
                    Integer.parseInt(parts[3].trim())
                ));
            }
        }
        return map;
    }
}
