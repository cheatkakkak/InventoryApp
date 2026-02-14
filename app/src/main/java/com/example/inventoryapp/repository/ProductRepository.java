package com.example.inventoryapp.repository;

import android.content.Context;
import com.example.inventoryapp.dao.ProductDao;
import com.example.inventoryapp.dao.TransactionDao;
import com.example.inventoryapp.model.Product;
import com.example.inventoryapp.model.Transaction;
import java.util.List;

public class ProductRepository {
    private ProductDao productDao;
    private TransactionDao transactionDao;

    public ProductRepository(Context context) {
        productDao = new ProductDao(context);
        transactionDao = new TransactionDao(context);
    }

    public void open() {
        productDao.open();
        transactionDao.open();
    }

    public void close() {
        productDao.close();
        transactionDao.close();
    }

    // Product CRUD operations
    public long addProduct(Product product) {
        return productDao.addProduct(product);
    }

    public Product getProductById(int id) {
        return productDao.getProduct(id);
    }

    public Product getProductByBarcode(String barcode) {
        return productDao.getProductByBarcode(barcode);
    }

    public Product getProductBySku(String sku) {
        return productDao.getProductBySku(sku);
    }

    public List<Product> getAllProducts() {
        return productDao.getAllProducts();
    }

    public List<Product> getProductsByEmployee(int employeeId) {
        return productDao.getProductsByEmployee(employeeId);
    }

    public List<Product> getLowStockProducts() {
        return productDao.getLowStockProducts();
    }

    public int updateProduct(Product product) {
        return productDao.updateProduct(product);
    }

    public int updateProductQuantity(int productId, int newQuantity) {
        return productDao.updateProductQuantity(productId, newQuantity);
    }

    public int deleteProduct(int productId) {
        return productDao.deleteProduct(productId);
    }

    public List<Product> searchProducts(String keyword) {
        return productDao.searchProducts(keyword);
    }

    public int getTotalProductsCount() {
        return productDao.getTotalProductsCount();
    }

    public double getTotalStockValue() {
        return productDao.getTotalStockValue();
    }

    // Stock operations with transaction recording
    public boolean stockIn(int productId, int quantity, String notes, int userId) {
        try {
            Product product = productDao.getProduct(productId);
            if (product == null) return false;

            // Update product quantity
            int newQuantity = product.getQuantity() + quantity;
            productDao.updateProductQuantity(productId, newQuantity);

            // Record transaction
            Transaction transaction = new Transaction(productId, "in", quantity, notes);
            transaction.setUserId(userId);
            transactionDao.addTransaction(transaction);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean stockOut(int productId, int quantity, String notes, int userId) {
        try {
            Product product = productDao.getProduct(productId);
            if (product == null) return false;

            // Check if enough stock
            if (product.getQuantity() < quantity) {
                return false;
            }

            // Update product quantity
            int newQuantity = product.getQuantity() - quantity;
            productDao.updateProductQuantity(productId, newQuantity);

            // Record transaction
            Transaction transaction = new Transaction(productId, "out", quantity, notes);
            transaction.setUserId(userId);
            transactionDao.addTransaction(transaction);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get product transaction history
    public List<Transaction> getProductTransactions(int productId) {
        return transactionDao.getTransactionsByProduct(productId);
    }

    // Get low stock count
    public int getLowStockCount() {
        List<Product> lowStockProducts = productDao.getLowStockProducts();
        return lowStockProducts.size();
    }

    public int getCategoryCount() {
        return productDao.getCategoryCount().size();
    }
}
