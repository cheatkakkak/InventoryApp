package com.example.inventoryapp.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.inventoryapp.R;
import com.example.inventoryapp.dao.ProductDao;
import com.example.inventoryapp.dao.TransactionDao;
import com.example.inventoryapp.model.Product;
import com.example.inventoryapp.model.Transaction;

public class StockOutActivity extends AppCompatActivity {

    private EditText etProductCode, etQuantity, etReason;
    private Button btnSubmit;
    private TextView tvResult;
    private ProductDao productDao;
    private TransactionDao transactionDao;
    private boolean isEditMode = false;
    private int transactionId = -1;
    private int oldQuantity = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_out);

        productDao = new ProductDao(this);
        transactionDao = new TransactionDao(this);

        initializeViews();

        if (getIntent().hasExtra("transaction_id")) {
            isEditMode = true;
            transactionId = getIntent().getIntExtra("transaction_id", -1);
            loadTransactionData();
        }

        btnSubmit.setOnClickListener(v -> {
            if (isEditMode) {
                updateStockOut();
            } else {
                processStockOut();
            }
        });
    }

    private void initializeViews() {
        etProductCode = findViewById(R.id.etProductCode);
        etQuantity = findViewById(R.id.etQuantity);
        etReason = findViewById(R.id.etReason);
        btnSubmit = findViewById(R.id.btnSubmit);
        tvResult = findViewById(R.id.tvResult);
    }

    private void loadTransactionData() {
        transactionDao.open();
        Transaction transaction = transactionDao.getTransaction(transactionId);
        transactionDao.close();

        if (transaction != null) {
            productDao.open();
            Product product = productDao.getProduct(transaction.getProductId());
            productDao.close();

            if (product != null) {
                etProductCode.setText(product.getSku());
                etQuantity.setText(String.valueOf(transaction.getQuantity()));
                etReason.setText(transaction.getNotes());
                oldQuantity = transaction.getQuantity();
            }
        }
    }

    private void processStockOut() {
        String productCode = etProductCode.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();
        String reason = etReason.getText().toString().trim();

        if (productCode.isEmpty() || quantityStr.isEmpty()) {
            showError("Product code and quantity are required");
            return;
        }

        int quantity = Integer.parseInt(quantityStr);

        productDao.open();
        Product product = productDao.getProductBySku(productCode);
        if (product == null) {
            product = productDao.getProductByBarcode(productCode);
        }

        if (product != null) {
            if (product.getQuantity() < quantity) {
                showError("Not enough stock");
                productDao.close();
                return;
            }

            Transaction transaction = new Transaction();
            transaction.setProductId(product.getId());
            transaction.setQuantity(quantity);
            transaction.setType("out");
            transaction.setNotes(reason);
            transaction.setUserId(1); // TODO: Replace with actual user ID

            transactionDao.open();
            long result = transactionDao.addTransaction(transaction);
            transactionDao.close();

            if (result != -1) {
                product.setQuantity(product.getQuantity() - quantity);
                productDao.updateProduct(product);
                showSuccess("Stock removed successfully!");
                clearForm();
            } else {
                showError("Failed to save transaction");
            }
        } else {
            showError("Product not found");
        }
        productDao.close();
    }

    private void updateStockOut() {
        String productCode = etProductCode.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();
        String reason = etReason.getText().toString().trim();

        if (productCode.isEmpty() || quantityStr.isEmpty()) {
            showError("Product code and quantity are required");
            return;
        }

        int newQuantity = Integer.parseInt(quantityStr);

        transactionDao.open();
        Transaction transaction = transactionDao.getTransaction(transactionId);

        if (transaction != null) {
            productDao.open();
            Product product = productDao.getProduct(transaction.getProductId());

            if (product != null) {
                int quantityDifference = newQuantity - oldQuantity;

                if (product.getQuantity() < quantityDifference) {
                    showError("Not enough stock");
                    productDao.close();
                    transactionDao.close();
                    return;
                }

                product.setQuantity(product.getQuantity() - quantityDifference);
                productDao.updateProduct(product);

                transaction.setQuantity(newQuantity);
                transaction.setNotes(reason);
                transactionDao.updateTransaction(transaction);

                showSuccess("Transaction updated successfully!");
                finish();
            } else {
                showError("Product not found");
            }
            productDao.close();
        }
        transactionDao.close();
    }

    private void showError(String message) {
        tvResult.setText(message);
        tvResult.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
        tvResult.setVisibility(View.VISIBLE);
    }

    private void showSuccess(String message) {
        tvResult.setText(message);
        tvResult.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
        tvResult.setVisibility(View.VISIBLE);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void clearForm() {
        etProductCode.setText("");
        etQuantity.setText("");
        etReason.setText("");
        etProductCode.requestFocus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productDao != null) {
            productDao.close();
        }
        if (transactionDao != null) {
            transactionDao.close();
        }
    }
}
