package com.example.inventoryapp.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import com.example.inventoryapp.R;
import com.example.inventoryapp.model.Product;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Arrays;
import java.util.List;

public class AddProductDialog extends Dialog {

    private Context context;
    private OnProductSavedListener listener;
    private TextInputEditText etProductName, etBarcode, etQuantity, etPrice, etMinStock;
    private AutoCompleteTextView etCategory;
    private TextInputLayout tilProductName;
    private Button btnSave, btnCancel;

    // Categories for dropdown
    private List<String> categories = Arrays.asList(
            "Electronics", "Clothing", "Food", "Beverages",
            "Stationery", "Tools", "Furniture", "Other"
    );

    public interface OnProductSavedListener {
        void onProductSaved(Product product);
    }

    public AddProductDialog(@NonNull Context context, OnProductSavedListener listener) {
        super(context);
        this.context = context;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_add_product);

        initViews();
        setupCategoryDropdown();
        setupClickListeners();
    }

    private void initViews() {
        etProductName = findViewById(R.id.etProductName);
        etBarcode = findViewById(R.id.etBarcode);
        etCategory = findViewById(R.id.etCategory);
        etQuantity = findViewById(R.id.etQuantity);
        etPrice = findViewById(R.id.etPrice);
        etMinStock = findViewById(R.id.etMinStock);
        tilProductName = findViewById(R.id.tilProductName);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupCategoryDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_dropdown_item_1line,
                categories
        );
        etCategory.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProduct();
            }
        });
    }

    private void saveProduct() {
        // Get values from inputs
        String name = etProductName.getText().toString().trim();
        String barcode = etBarcode.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String minStockStr = etMinStock.getText().toString().trim();

        // Validation
        if (name.isEmpty()) {
            tilProductName.setError("Product name is required");
            return;
        } else {
            tilProductName.setError(null);
        }

        try {
            // Parse numeric values
            int quantity = quantityStr.isEmpty() ? 0 : Integer.parseInt(quantityStr);
            double price = priceStr.isEmpty() ? 0.0 : Double.parseDouble(priceStr);
            int minStock = minStockStr.isEmpty() ? 10 : Integer.parseInt(minStockStr);

            // Validate numeric values
            if (quantity < 0) {
                Toast.makeText(context, "Quantity cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }

            if (price < 0) {
                Toast.makeText(context, "Price cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }

            if (minStock < 0) {
                Toast.makeText(context, "Minimum stock cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create product object
            Product product = new Product();
            product.setName(name);
            product.setBarcode(barcode.isEmpty() ? null : barcode);
            product.setCategory(category.isEmpty() ? "Other" : category);
            product.setQuantity(quantity);
            product.setPrice(price);
            product.setReorderPoint(minStock);
            product.setCreatedAt(java.text.SimpleDateFormat.getDateTimeInstance().format(new java.util.Date()));

            // Call listener
            if (listener != null) {
                listener.onProductSaved(product);
            }

            dismiss();

        } catch (NumberFormatException e) {
            Toast.makeText(context, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        }
    }
}
