package com.example.inventoryapp.utils;

import android.content.Context;
import android.os.Environment;
import com.example.inventoryapp.dao.ProductDao;
import com.example.inventoryapp.dao.TransactionDao;
import com.example.inventoryapp.model.Product;
import com.example.inventoryapp.model.Transaction;
import com.opencsv.CSVWriter; // បណ្ណាល័យនេះនឹងលែង Error បន្ទាប់ពី Sync Gradle
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExportManager {

    private Context context;
    private ProductDao productDao;
    private TransactionDao transactionDao;

    public ExportManager(Context context) {
        this.context = context;
        this.productDao = new ProductDao(context);
        this.transactionDao = new TransactionDao(context);

        productDao.open();
        transactionDao.open();
    }

    /**
     * បង្កើតទីតាំងរក្សាទុកឯកសារដែលសុវត្ថិភាព (Scoped Storage)
     */
    private File getExportDirectory() {
        // ប្រើ getExternalFilesDir ដើម្បីជៀសវាងបញ្ហាសិទ្ធិ (Permission) លើ Android ជំនាន់ថ្មី
        File exportDir = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "InventoryExports");
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }
        return exportDir;
    }

    public String exportAllDataToCsv() throws IOException {
        File exportDir = getExportDirectory();
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String fileName = "inventory_full_export_" + timeStamp + ".csv";
        File file = new File(exportDir, fileName);

        try (CSVWriter writer = new CSVWriter(new FileWriter(file))) {
            // សរសេរក្បាលទំព័រ (Header)
            writer.writeNext(new String[]{"Inventory Management System - Complete Export"});
            writer.writeNext(new String[]{"Export Date: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date())});
            writer.writeNext(new String[]{""});

            // នាំចេញទិន្នន័យទំនិញ (Products)
            writer.writeNext(new String[]{"PRODUCTS"});
            writer.writeNext(new String[]{"ID", "Name", "SKU", "Category", "Quantity", "Price", "Value"});

            List<Product> products = productDao.getAllProducts();
            for (Product product : products) {
                writer.writeNext(new String[]{
                        String.valueOf(product.getId()),
                        product.getName(),
                        product.getSku(),
                        product.getCategory(),
                        String.valueOf(product.getQuantity()),
                        String.format(Locale.getDefault(), "%.2f", product.getPrice()),
                        String.format(Locale.getDefault(), "%.2f", product.getPrice() * product.getQuantity())
                });
            }

            writer.writeNext(new String[]{""});

            // នាំចេញប្រតិបត្តិការ (Transactions)
            writer.writeNext(new String[]{"TRANSACTIONS"});
            writer.writeNext(new String[]{"ID", "Type", "Qty", "Date", "Notes"});

            List<Transaction> transactions = transactionDao.getAllTransactions();
            for (Transaction transaction : transactions) {
                writer.writeNext(new String[]{
                        String.valueOf(transaction.getId()),
                        transaction.getType(),
                        String.valueOf(transaction.getQuantity()),
                        transaction.getDate(),
                        transaction.getNotes() != null ? transaction.getNotes() : ""
                });
            }
        }

        return file.getAbsolutePath();
    }

    public void close() {
        if (productDao != null) productDao.close();
        if (transactionDao != null) transactionDao.close();
    }
}