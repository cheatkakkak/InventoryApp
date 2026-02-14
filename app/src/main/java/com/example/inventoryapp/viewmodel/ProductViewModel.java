package com.example.inventoryapp.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.inventoryapp.model.Product;
import com.example.inventoryapp.repository.ProductRepository;
import java.util.List;

public class ProductViewModel extends AndroidViewModel {
    private final ProductRepository repository;
    private final MutableLiveData<List<Product>> products;
    private final MutableLiveData<List<Product>> lowStockProducts;
    private final MutableLiveData<Integer> totalProducts;
    private final MutableLiveData<Double> totalStockValue;

    public ProductViewModel(Application application) {
        super(application);
        repository = new ProductRepository(application);
        repository.open();

        products = new MutableLiveData<>();
        lowStockProducts = new MutableLiveData<>();
        totalProducts = new MutableLiveData<>();
        totalStockValue = new MutableLiveData<>();

        loadAllData();
    }

    public void loadAllData() {
        new Thread(() -> {
            List<Product> productList = repository.getAllProducts();
            products.postValue(productList);

            List<Product> lowStock = repository.getLowStockProducts();
            lowStockProducts.postValue(lowStock);

            int total = repository.getTotalProductsCount();
            totalProducts.postValue(total);

            double value = repository.getTotalStockValue();
            totalStockValue.postValue(value);
        }).start();
    }

    public void loadProductsByEmployee(int employeeId) {
        new Thread(() -> {
            List<Product> productList = repository.getProductsByEmployee(employeeId);
            products.postValue(productList);
        }).start();
    }

    public LiveData<List<Product>> getAllProducts() {
        return products;
    }

    public LiveData<List<Product>> getProductsByEmployee(int employeeId) {
        loadProductsByEmployee(employeeId);
        return products;
    }

    public LiveData<Product> getProductById(int productId) {
        MutableLiveData<Product> product = new MutableLiveData<>();
        new Thread(() -> {
            product.postValue(repository.getProductById(productId));
        }).start();
        return product;
    }

    public LiveData<List<Product>> getLowStockProducts() {
        return lowStockProducts;
    }

    public LiveData<Integer> getTotalProductsCount() {
        return totalProducts;
    }

    public LiveData<Double> getTotalStockValue() {
        return totalStockValue;
    }

    public void addProduct(Product product) {
        new Thread(() -> {
            repository.addProduct(product);
            loadAllData();
        }).start();
    }

    public void updateProduct(Product product) {
        new Thread(() -> {
            repository.updateProduct(product);
            loadAllData();
        }).start();
    }

    public void deleteProduct(int productId) {
        new Thread(() -> {
            repository.deleteProduct(productId);
            loadAllData();
        }).start();
    }

    public void searchProducts(String keyword) {
        new Thread(() -> {
            List<Product> results = repository.searchProducts(keyword);
            products.postValue(results);
        }).start();
    }

    public boolean stockIn(int productId, int quantity, String notes, int userId) {
        return repository.stockIn(productId, quantity, notes, userId);
    }

    public boolean stockOut(int productId, int quantity, String notes, int userId) {
        return repository.stockOut(productId, quantity, notes, userId);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        repository.close();
    }
}
