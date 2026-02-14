package com.example.inventoryapp.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.inventoryapp.model.DashboardStats;
import com.example.inventoryapp.model.Product;
import com.example.inventoryapp.model.Transaction;
import com.example.inventoryapp.repository.ProductRepository;
import com.example.inventoryapp.repository.TransactionRepository;
import java.util.List;

public class DashboardViewModel extends AndroidViewModel {
    private ProductRepository productRepository;
    private TransactionRepository transactionRepository;

    private MutableLiveData<DashboardStats> dashboardStats = new MutableLiveData<>();
    private MutableLiveData<List<Product>> lowStockProducts = new MutableLiveData<>();
    private MutableLiveData<List<Transaction>> recentTransactions = new MutableLiveData<>();

    public DashboardViewModel(Application application) {
        super(application);
        productRepository = new ProductRepository(application);
        transactionRepository = new TransactionRepository(application);

        productRepository.open();
        transactionRepository.open();

        loadDashboardData();
    }

    public LiveData<DashboardStats> getDashboardStats() {
        return dashboardStats;
    }

    public LiveData<List<Product>> getLowStockProducts() {
        return lowStockProducts;
    }

    public LiveData<List<Transaction>> getRecentTransactions() {
        return recentTransactions;
    }

    public void loadDashboardData() {
        new Thread(() -> {
            // Load product statistics
            int total = productRepository.getTotalProductsCount();
            int lowStock = productRepository.getLowStockCount();
            double totalValue = productRepository.getTotalStockValue();
            int todayTransactions = transactionRepository.getTodayTransactionCount();
            int totalCategories = productRepository.getCategoryCount();

            DashboardStats stats = new DashboardStats(total, lowStock, totalValue, todayTransactions, totalCategories);
            dashboardStats.postValue(stats);

            List<Product> lowStockItems = productRepository.getLowStockProducts();
            lowStockProducts.postValue(lowStockItems);

            // Load recent transactions
            List<Transaction> recent = transactionRepository.getRecentTransactions(10);
            recentTransactions.postValue(recent);
        }).start();
    }

    public void refreshData() {
        loadDashboardData();
    }

    public boolean stockIn(int productId, int quantity, String notes, int userId) {
        return productRepository.stockIn(productId, quantity, notes, userId);
    }

    public boolean stockOut(int productId, int quantity, String notes, int userId) {
        return productRepository.stockOut(productId, quantity, notes, userId);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        productRepository.close();
        transactionRepository.close();
    }
}