package com.example.inventoryapp.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.inventoryapp.R;
import com.example.inventoryapp.adapter.ViewPagerAdapter;
import com.example.inventoryapp.fragment.ProductMainFragment;
import com.example.inventoryapp.fragment.ProductToolsFragment;
import com.example.inventoryapp.model.Product;
import com.example.inventoryapp.viewmodel.ProductViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class ProductDetailActivity extends AppCompatActivity {

    private ProductViewModel productViewModel;
    private Product currentProduct;
    private ViewPagerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        TabLayout tabLayout = findViewById(R.id.tabs);
        ViewPager2 viewPager = findViewById(R.id.viewpager);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);

        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        int productId = getIntent().getIntExtra("PRODUCT_ID", -1);
        if (productId != -1) {
            productViewModel.getProductById(productId).observe(this, product -> {
                currentProduct = product;
                if (currentProduct != null) {
                    adapter = new ViewPagerAdapter(this);
                    adapter.addFragment(ProductMainFragment.newInstance(currentProduct), "Main");
                    adapter.addFragment(new ProductToolsFragment(), "Tools");

                    viewPager.setAdapter(adapter);

                    new TabLayoutMediator(tabLayout, viewPager,
                            (tab, position) -> tab.setText(adapter.getPageTitle(position))
                    ).attach();
                }
            });
        }

        btnSave.setOnClickListener(v -> saveProduct());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveProduct() {
        if (currentProduct != null) {
            ((ProductMainFragment) adapter.getFragment(0)).collectData(currentProduct);
            ((ProductToolsFragment) adapter.getFragment(1)).collectData(currentProduct);

            productViewModel.updateProduct(currentProduct);
            Toast.makeText(this, "Product updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update product", Toast.LENGTH_SHORT).show();
        }
    }
}
