package com.example.inventoryapp.model;

import java.util.Locale;

public class DashboardStats {
    private final int totalProducts;
    private final int lowStockCount;
    private final double totalStockValue;
    private final int todayTransactions;
    private final int totalCategories;

    public DashboardStats(int totalProducts, int lowStockCount, double totalStockValue,
                          int todayTransactions, int totalCategories) {
        this.totalProducts = totalProducts;
        this.lowStockCount = lowStockCount;
        this.totalStockValue = totalStockValue;
        this.todayTransactions = todayTransactions;
        this.totalCategories = totalCategories;
    }

    // Getters
    public int getTotalProducts() {
        return totalProducts;
    }

    public int getLowStockCount() {
        return lowStockCount;
    }

    public double getTotalStockValue() {
        return totalStockValue;
    }

    public int getTodayTransactions() {
        return todayTransactions;
    }

    public int getTotalCategories() {
        return totalCategories;
    }

    public String getFormattedStockValue() {
        if (totalStockValue >= 1000000) {
            return String.format(Locale.US, "$%.2fM", totalStockValue / 1000000);
        } else if (totalStockValue >= 1000) {
            return String.format(Locale.US, "$%.2fK", totalStockValue / 1000);
        } else {
            return String.format(Locale.US, "$%.2f", totalStockValue);
        }
    }
}
