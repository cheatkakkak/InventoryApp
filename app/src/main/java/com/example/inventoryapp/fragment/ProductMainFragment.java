package com.example.inventoryapp.fragment;

import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.inventoryapp.R;
import com.example.inventoryapp.model.Product;
import com.google.android.material.textfield.TextInputEditText;

public class ProductMainFragment extends Fragment {

    private ImageView ivProductImage;
    private TextInputEditText etName, etQuantity, etPrice;
    private AutoCompleteTextView spinnerCategory;
    private Product currentProduct;

    public static ProductMainFragment newInstance(Product product) {
        ProductMainFragment fragment = new ProductMainFragment();
        Bundle args = new Bundle();
        args.putSerializable("product", product);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                currentProduct = getArguments().getSerializable("product", Product.class);
            } else {
                currentProduct = (Product) getArguments().getSerializable("product");
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_main, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ivProductImage = view.findViewById(R.id.ivProductImage);
        etName = view.findViewById(R.id.etName);
        etQuantity = view.findViewById(R.id.etQuantity);
        etPrice = view.findViewById(R.id.etPrice);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);

        if (currentProduct != null) {
            populateData(currentProduct);
        }
    }

    public void populateData(Product product) {
        if (product != null) {
            etName.setText(product.getName());
            etQuantity.setText(String.valueOf(product.getQuantity()));
            etPrice.setText(String.valueOf(product.getPrice()));
            spinnerCategory.setText(product.getCategory());
            if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
                Glide.with(this).load(product.getImagePath()).into(ivProductImage);
            }
        }
    }

    public void collectData(Product product) {
        if (product != null) {
            product.setName(etName.getText().toString());
            try {
                product.setQuantity(Integer.parseInt(etQuantity.getText().toString()));
            } catch (NumberFormatException e) {
                product.setQuantity(0);
            }
            try {
                product.setPrice(Double.parseDouble(etPrice.getText().toString()));
            } catch (NumberFormatException e) {
                product.setPrice(0.0);
            }
            product.setCategory(spinnerCategory.getText().toString());
        }
    }
}
