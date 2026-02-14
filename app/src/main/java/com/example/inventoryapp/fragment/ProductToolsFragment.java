package com.example.inventoryapp.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.inventoryapp.R;
import com.example.inventoryapp.model.Product;
import com.google.android.material.textfield.TextInputEditText;

public class ProductToolsFragment extends Fragment {

    private TextInputEditText etSku, etReorderPoint, etBarcode, etSupplier, etLocation, etDescription;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_tools, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        etSku = view.findViewById(R.id.etSku);
        etReorderPoint = view.findViewById(R.id.etReorderPoint);
        etBarcode = view.findViewById(R.id.etBarcode);
        etSupplier = view.findViewById(R.id.etSupplier);
        etLocation = view.findViewById(R.id.etLocation);
        etDescription = view.findViewById(R.id.etDescription);
    }

    public void populateData(Product product) {
        if (product != null) {
            etSku.setText(product.getSku());
            etReorderPoint.setText(String.valueOf(product.getReorderPoint()));
            etBarcode.setText(product.getBarcode());
            etSupplier.setText(product.getSupplier());
            etLocation.setText(product.getLocation());
            etDescription.setText(product.getDescription());
        }
    }

    public void collectData(Product product) {
        if (product != null && etSku != null) {
            product.setSku(etSku.getText().toString());
            try {
                product.setReorderPoint(Integer.parseInt(etReorderPoint.getText().toString()));
            } catch (NumberFormatException e) {
                product.setReorderPoint(0);
            }
            product.setBarcode(etBarcode.getText().toString());
            product.setSupplier(etSupplier.getText().toString());
            product.setLocation(etLocation.getText().toString());
            product.setDescription(etDescription.getText().toString());
        }
    }
}
