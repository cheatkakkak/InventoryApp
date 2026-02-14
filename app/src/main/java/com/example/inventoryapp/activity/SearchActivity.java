package com.example.inventoryapp.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.inventoryapp.R;
import com.example.inventoryapp.adapter.ProductSearchAdapter;
import com.example.inventoryapp.dao.ProductDao;
import com.example.inventoryapp.model.Product;
import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private EditText etSearch;
    private ListView listViewResults;
    private TextView tvNoResults;
    private ProductDao productDao;
    private ProductSearchAdapter adapter;
    private List<Product> allProducts;
    private List<Product> searchResults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Initialize views
        etSearch = findViewById(R.id.etSearch);
        listViewResults = findViewById(R.id.listViewResults);
        tvNoResults = findViewById(R.id.tvNoResults);

        // Initialize ProductDao
        productDao = new ProductDao(this);
        productDao.open();

        // Load all products
        loadAllProducts();

        // Setup adapter
        searchResults = new ArrayList<>();
        adapter = new ProductSearchAdapter(this, searchResults);
        listViewResults.setAdapter(adapter);

        // Setup search functionality
        setupSearch();

        // Setup item click listener
        setupItemClickListener();
    }

    private void loadAllProducts() {
        allProducts = productDao.getAllProducts();
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Request focus and show keyboard
        etSearch.requestFocus();
    }

    private void setupItemClickListener() {
        listViewResults.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Product product = searchResults.get(position);
                openProductDetails(product);
            }
        });
    }

    private void searchProducts(String query) {
        searchResults.clear();

        if (query.isEmpty()) {
            // Show all products if search is empty
            searchResults.addAll(allProducts);
        } else {
            // Filter products based on search query
            String lowerCaseQuery = query.toLowerCase();
            for (Product product : allProducts) {
                if (matchesSearch(product, lowerCaseQuery)) {
                    searchResults.add(product);
                }
            }
        }

        // Update UI
        adapter.notifyDataSetChanged();

        if (searchResults.isEmpty() && !query.isEmpty()) {
            tvNoResults.setVisibility(View.VISIBLE);
            listViewResults.setVisibility(View.GONE);
        } else {
            tvNoResults.setVisibility(View.GONE);
            listViewResults.setVisibility(View.VISIBLE);
        }
    }

    private boolean matchesSearch(Product product, String query) {
        return product.getName().toLowerCase().contains(query) ||
                product.getSku().toLowerCase().contains(query) ||
                (product.getCategory() != null && product.getCategory().toLowerCase().contains(query)) ||
                (product.getBarcode() != null && product.getBarcode().toLowerCase().contains(query)) ||
                (product.getDescription() != null && product.getDescription().toLowerCase().contains(query));
    }

    private void openProductDetails(Product product) {
        Intent intent = new Intent(this, ProductDetailActivity.class);
        intent.putExtra("PRODUCT_ID", product.getId());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh product list
        loadAllProducts();
        searchProducts(etSearch.getText().toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productDao != null) {
            productDao.close();
        }
    }
}