package com.example.inventoryapp.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;
import com.example.inventoryapp.model.Product;
import com.example.inventoryapp.model.Transaction;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Date;
import java.util.List;

public class PdfGenerator {

    public static String generateInventoryReport(Context context, List<Product> products, String fileName) {
        return createPdf(products, null, fileName, "Inventory Report");
    }

    public static String generateLowStockReport(Context context, List<Product> products, String fileName) {
        return createPdf(products, null, fileName, "Low Stock Warning Report");
    }

    public static String generateTransactionReport(Context context, List<Transaction> transactions, Date start, Date end, String fileName) {
        return createPdf(null, transactions, fileName, "Transaction History Report");
    }

    public static String generateStockValueReport(Context context, List<Product> products, String fileName) {
        return createPdf(products, null, fileName, "Stock Value Report");
    }

    private static String createPdf(List<Product> products, List<Transaction> transactions, String fileName, String title) {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 Size
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        paint.setTextSize(18f);
        paint.setFakeBoldText(true);
        canvas.drawText(title, 20, 50, paint);

        paint.setTextSize(12f);
        paint.setFakeBoldText(false);
        int y = 100;

        if (title.equals("Stock Value Report")) {
            canvas.drawText("Item Name", 20, y, paint);
            canvas.drawText("Quantity", 250, y, paint);
            canvas.drawText("Price", 350, y, paint);
            canvas.drawText("Total Value", 450, y, paint);
        } else {
            canvas.drawText("Item Name", 20, y, paint);
            canvas.drawText("Quantity/Type", 300, y, paint);
            canvas.drawText("Value/Date", 450, y, paint);
        }

        canvas.drawLine(20, y + 5, 570, y + 5, paint);
        y += 30;

        if (products != null) {
            if (title.equals("Stock Value Report")) {
                for (Product p : products) {
                    canvas.drawText(p.getName(), 20, y, paint);
                    canvas.drawText(String.valueOf(p.getQuantity()), 250, y, paint);
                    canvas.drawText(String.format("$%.2f", p.getPrice()), 350, y, paint);
                    canvas.drawText(String.format("$%.2f", p.getPrice() * p.getQuantity()), 450, y, paint);
                    y += 25;
                }
            } else {
                for (Product p : products) {
                    canvas.drawText(p.getName(), 20, y, paint);
                    canvas.drawText(String.valueOf(p.getQuantity()), 300, y, paint);
                    canvas.drawText("$" + p.getPrice(), 450, y, paint);
                    y += 25;
                }
            }
        } else if (transactions != null) {
            for (Transaction t : transactions) {
                canvas.drawText(t.getProductName(), 20, y, paint);
                canvas.drawText(t.getType(), 300, y, paint);
                canvas.drawText(t.getDate(), 450, y, paint);
                y += 25;
            }
        }

        document.finishPage(page);
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
        try {
            document.writeTo(new FileOutputStream(file));
            document.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            document.close();
            return null;
        }
    }
}