package com.example.inventoryapp.model;

import java.util.Objects;

public class Transaction {
    private int id;
    private int productId;
    private String type; // "in" or "out"
    private int quantity;
    private String date;
    private String notes;
    private int userId;
    private String productName; // For display purposes

    // Constructors
    public Transaction() {}

    public Transaction(int productId, String type, int quantity, String notes) {
        this.productId = productId;
        this.type = type;
        this.quantity = quantity;
        this.notes = notes;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return id == that.id &&
                productId == that.productId &&
                quantity == that.quantity &&
                userId == that.userId &&
                Objects.equals(type, that.type) &&
                Objects.equals(date, that.date) &&
                Objects.equals(notes, that.notes) &&
                Objects.equals(productName, that.productName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId, type, quantity, date, notes, userId, productName);
    }
}
