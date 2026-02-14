package com.example.inventoryapp.model;

public class LowStockAlert {
    private int productId;
    private String productName;
    private String sku;
    private int currentQuantity;
    private int reorderPoint;
    private int deficit;
    private String category;

    public LowStockAlert() {}

    public LowStockAlert(Product product) {
        this.productId = product.getId();
        this.productName = product.getName();
        this.sku = product.getSku();
        this.currentQuantity = product.getQuantity();
        this.reorderPoint = product.getReorderPoint();
        this.deficit = product.getReorderPoint() - product.getQuantity();
        this.category = product.getCategory();
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public int getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(int currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public int getReorderPoint() {
        return reorderPoint;
    }

    public void setReorderPoint(int reorderPoint) {
        this.reorderPoint = reorderPoint;
    }

    public int getDeficit() {
        return deficit;
    }

    public void setDeficit(int deficit) {
        this.deficit = deficit;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getAlertMessage() {
        return String.format("%s (SKU: %s) is low on stock. Current: %d, Reorder Point: %d. Order %d more units.",
                productName, sku, currentQuantity, reorderPoint, deficit);
    }
}