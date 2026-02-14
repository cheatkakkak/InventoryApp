package com.example.inventoryapp.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.inventoryapp.R;
import com.example.inventoryapp.dao.ProductDao;
import com.example.inventoryapp.model.Product;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class AddProductActivity extends AppCompatActivity {

    private TextInputEditText etProductName, etBarcode, etQuantity, etPrice, etMinStock;
    private AutoCompleteTextView etCategory;
    private ImageView ivProductImage;
    private Button btnAddImage, btnSave, btnCancel;
    private ProductDao productDao;
    private Uri imageUri;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    imageUri = result.getData().getData();
                    ivProductImage.setImageURI(imageUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        initViews();
        productDao = new ProductDao(this);
        productDao.open();

        setupCategoryAutoComplete();

        btnAddImage.setOnClickListener(v -> openImagePicker());
        btnSave.setOnClickListener(v -> saveProduct());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void initViews() {
        ivProductImage = findViewById(R.id.ivProductImage);
        btnAddImage = findViewById(R.id.btnAddImage);
        etProductName = findViewById(R.id.etProductName);
        etBarcode = findViewById(R.id.etBarcode);
        etCategory = findViewById(R.id.etCategory);
        etQuantity = findViewById(R.id.etQuantity);
        etPrice = findViewById(R.id.etPrice);
        etMinStock = findViewById(R.id.etMinStock);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupCategoryAutoComplete() {
        String[] categories = {"Electronics", "Clothing", "Food", "Books", "Toys", "Home", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        etCategory.setAdapter(adapter);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;

            File directory = getApplicationContext().getDir("images", MODE_PRIVATE);
            File file = new File(directory, "IMG_" + System.currentTimeMillis() + ".jpg");

            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
            inputStream.close();
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void saveProduct() {
        String name = etProductName.getText().toString().trim();
        String barcode = etBarcode.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String minStockStr = etMinStock.getText().toString().trim();

        if (name.isEmpty()) {
            etProductName.setError("Product name is required");
            etProductName.requestFocus();
            return;
        }

        if (productDao.isBarcodeExist(barcode)) {
            Toast.makeText(this, "Product with this barcode already exists", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity = 0;
        double price = 0.0;
        int minStock = 0;

        try {
            if (!quantityStr.isEmpty()) quantity = Integer.parseInt(quantityStr);
            if (!priceStr.isEmpty()) price = Double.parseDouble(priceStr);
            if (!minStockStr.isEmpty()) minStock = Integer.parseInt(minStockStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        Product product = new Product();
        product.setName(name);
        product.setBarcode(barcode);
        product.setCategory(category);
        product.setQuantity(quantity);
        product.setPrice(price);
        product.setReorderPoint(minStock);
        if (imageUri != null) {
            String imagePath = saveImageToInternalStorage(imageUri);
            product.setImagePath(imagePath);
        }

        long result = productDao.addProduct(product);

        if (result != -1) {
            Toast.makeText(this, "Product added successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to add product", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        productDao.close();
    }
}
