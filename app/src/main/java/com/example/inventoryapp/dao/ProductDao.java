package com.example.inventoryapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.inventoryapp.database.DatabaseHelper;
import com.example.inventoryapp.model.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    private SQLiteDatabase db;
    private DatabaseHelper dbHelper;

    public ProductDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    public long addProduct(Product product) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, product.getName());
        values.put(DatabaseHelper.COLUMN_SKU, product.getSku());
        values.put(DatabaseHelper.COLUMN_CATEGORY, product.getCategory());
        values.put(DatabaseHelper.COLUMN_QUANTITY, product.getQuantity());
        values.put(DatabaseHelper.COLUMN_REORDER_POINT, product.getReorderPoint());
        values.put(DatabaseHelper.COLUMN_BARCODE, product.getBarcode());
        values.put(DatabaseHelper.COLUMN_DESCRIPTION, product.getDescription());
        values.put(DatabaseHelper.COLUMN_PRICE, product.getPrice());
        values.put(DatabaseHelper.COLUMN_SUPPLIER, product.getSupplier());
        values.put(DatabaseHelper.COLUMN_LOCATION, product.getLocation());
        values.put(DatabaseHelper.COLUMN_IMAGE_PATH, product.getImagePath());

        return db.insert(DatabaseHelper.TABLE_PRODUCTS, null, values);
    }

    public boolean isBarcodeExist(String barcode) {
        Cursor cursor = db.query(DatabaseHelper.TABLE_PRODUCTS, new String[]{DatabaseHelper.COLUMN_ID},
                DatabaseHelper.COLUMN_BARCODE + " = ?", new String[]{barcode}, null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }


    public Product getProduct(int id) {
        Cursor cursor = db.query(DatabaseHelper.TABLE_PRODUCTS, null,
                DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Product product = cursorToProduct(cursor);
            cursor.close();
            return product;
        }

        return null;
    }

    public Product getProductBySku(String sku) {
        Cursor cursor = db.query(DatabaseHelper.TABLE_PRODUCTS, null,
                DatabaseHelper.COLUMN_SKU + " = ?", new String[]{sku}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Product product = cursorToProduct(cursor);
            cursor.close();
            return product;
        }

        return null;
    }

    public Product getProductByBarcode(String barcode) {
        Cursor cursor = db.query(DatabaseHelper.TABLE_PRODUCTS, null,
                DatabaseHelper.COLUMN_BARCODE + " = ?", new String[]{barcode}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Product product = cursorToProduct(cursor);
            cursor.close();
            return product;
        }

        return null;
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        Cursor cursor = db.query(DatabaseHelper.TABLE_PRODUCTS, null, null, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                products.add(cursorToProduct(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return products;
    }

    public List<Product> getProductsByEmployee(int employeeId) {
        List<Product> products = new ArrayList<>();
        String query = "SELECT DISTINCT p.* FROM " + DatabaseHelper.TABLE_PRODUCTS + " p INNER JOIN " + 
                       DatabaseHelper.TABLE_TRANSACTIONS + " t ON p." + DatabaseHelper.COLUMN_ID + " = t." + 
                       DatabaseHelper.COLUMN_TRANSACTION_PRODUCT_ID + " WHERE t." + DatabaseHelper.COLUMN_TRANSACTION_USER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(employeeId)});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                products.add(cursorToProduct(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return products;
    }

    public List<Product> getLowStockProducts() {
        List<Product> products = new ArrayList<>();
        Cursor cursor = db.query(DatabaseHelper.TABLE_PRODUCTS, null,
                DatabaseHelper.COLUMN_QUANTITY + " <= " + DatabaseHelper.COLUMN_REORDER_POINT, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                products.add(cursorToProduct(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return products;
    }

    public int updateProduct(Product product) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, product.getName());
        values.put(DatabaseHelper.COLUMN_SKU, product.getSku());
        values.put(DatabaseHelper.COLUMN_CATEGORY, product.getCategory());
        values.put(DatabaseHelper.COLUMN_QUANTITY, product.getQuantity());
        values.put(DatabaseHelper.COLUMN_REORDER_POINT, product.getReorderPoint());
        values.put(DatabaseHelper.COLUMN_BARCODE, product.getBarcode());
        values.put(DatabaseHelper.COLUMN_DESCRIPTION, product.getDescription());
        values.put(DatabaseHelper.COLUMN_PRICE, product.getPrice());
        values.put(DatabaseHelper.COLUMN_SUPPLIER, product.getSupplier());
        values.put(DatabaseHelper.COLUMN_LOCATION, product.getLocation());
        values.put(DatabaseHelper.COLUMN_IMAGE_PATH, product.getImagePath());

        return db.update(DatabaseHelper.TABLE_PRODUCTS, values,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(product.getId())});
    }

    public int updateProductQuantity(int productId, int newQuantity) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_QUANTITY, newQuantity);

        return db.update(DatabaseHelper.TABLE_PRODUCTS, values,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(productId)});
    }

    public int deleteProduct(int productId) {
        return db.delete(DatabaseHelper.TABLE_PRODUCTS,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(productId)});
    }

    public List<Product> searchProducts(String keyword) {
        List<Product> products = new ArrayList<>();
        String selection = DatabaseHelper.COLUMN_NAME + " LIKE ? OR " + DatabaseHelper.COLUMN_SKU + " LIKE ?";
        String[] selectionArgs = new String[]{"%" + keyword + "%", "%" + keyword + "%"};
        Cursor cursor = db.query(DatabaseHelper.TABLE_PRODUCTS, null, selection, selectionArgs, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                products.add(cursorToProduct(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return products;
    }

    public int getTotalProductsCount() {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_PRODUCTS, null);
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public double getTotalStockValue() {
        Cursor cursor = db.rawQuery("SELECT SUM(" + DatabaseHelper.COLUMN_QUANTITY + " * " + DatabaseHelper.COLUMN_PRICE + ") FROM " + DatabaseHelper.TABLE_PRODUCTS, null);
        double totalValue = 0;
        if (cursor != null && cursor.moveToFirst()) {
            totalValue = cursor.getDouble(0);
            cursor.close();
        }
        return totalValue;
    }

    public List<String> getCategoryCount() {
        List<String> categoryCount = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT " + DatabaseHelper.COLUMN_CATEGORY + ", COUNT(*) FROM " + DatabaseHelper.TABLE_PRODUCTS + " GROUP BY " + DatabaseHelper.COLUMN_CATEGORY, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                categoryCount.add(cursor.getString(0) + ": " + cursor.getInt(1));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return categoryCount;
    }

    private Product cursorToProduct(Cursor cursor) {
        Product product = new Product();
        product.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
        product.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME)));
        product.setSku(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SKU)));
        product.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY)));
        product.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_QUANTITY)));
        product.setReorderPoint(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_REORDER_POINT)));
        product.setBarcode(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BARCODE)));
        product.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)));
        product.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRICE)));
        product.setSupplier(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SUPPLIER)));
        product.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOCATION)));
        product.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IMAGE_PATH)));

        return product;
    }
}
