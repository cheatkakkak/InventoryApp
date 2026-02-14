package com.example.inventoryapp.utils;

import android.content.Context;
import android.os.Environment;
import com.example.inventoryapp.model.Product;
import com.example.inventoryapp.model.Transaction;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class CsvExporter {

    public static String exportProductsToCsv(Context context, List<Product> products, String fileName) {
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
        try {
            FileWriter writer = new FileWriter(file);
            writer.append("Name,Quantity,Price\n");
            for (Product p : products) {
                writer.append(p.getName()).append(",")
                        .append(String.valueOf(p.getQuantity())).append(",")
                        .append(String.valueOf(p.getPrice())).append("\n");
                }
            writer.flush();
            writer.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    public static String exportStockValueToCsv(Context context, List<Product> products, String fileName) {
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
        try {
            FileWriter writer = new FileWriter(file);
            writer.append("Name,Quantity,Price,Total Value\n");
            for (Product p : products) {
                writer.append(p.getName()).append(",")
                        .append(String.valueOf(p.getQuantity())).append(",")
                        .append(String.valueOf(p.getPrice())).append(",")
                        .append(String.valueOf(p.getQuantity() * p.getPrice())).append("\n");
            }
            writer.flush();
            writer.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    public static String exportTransactionsToCsv(Context context, List<Transaction> transactions, String fileName) {
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
        try {
            FileWriter writer = new FileWriter(file);
            writer.append("Product,Type,Quantity,Date\n");
            for (Transaction t : transactions) {
                writer.append(t.getProductName()).append(",")
                        .append(t.getType()).append(",")
                        .append(String.valueOf(t.getQuantity())).append(",")
                        .append(t.getDate()).append("\n");
            }
            writer.flush();
            writer.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }
}