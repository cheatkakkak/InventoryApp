package com.example.inventoryapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.inventoryapp.database.DatabaseHelper;
import com.example.inventoryapp.model.Transaction;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {
    private SQLiteDatabase db;
    private DatabaseHelper dbHelper;

    public TransactionDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    // Add a new transaction
    public long addTransaction(Transaction transaction) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_PRODUCT_ID, transaction.getProductId());
        values.put(DatabaseHelper.COLUMN_TRANSACTION_TYPE, transaction.getType());
        values.put(DatabaseHelper.COLUMN_TRANSACTION_QUANTITY, transaction.getQuantity());
        values.put(DatabaseHelper.COLUMN_NOTES, transaction.getNotes());
        values.put(DatabaseHelper.COLUMN_TRANSACTION_USER_ID, transaction.getUserId());

        return db.insert(DatabaseHelper.TABLE_TRANSACTIONS, null, values);
    }

    // Get transaction by ID
    public Transaction getTransaction(int id) {
        Cursor cursor = db.query(DatabaseHelper.TABLE_TRANSACTIONS,
                null,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Transaction transaction = cursorToTransaction(cursor);
            cursor.close();
            return transaction;
        }
        return null;
    }

    // Get all transactions
    public List<Transaction> getAllTransactions() {
        List<Transaction> transactionList = new ArrayList<>();
        String query = "SELECT t.*, p." + DatabaseHelper.COLUMN_NAME + " as product_name " +
                "FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " t " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PRODUCTS + " p " +
                "ON t." + DatabaseHelper.COLUMN_PRODUCT_ID + " = p." + DatabaseHelper.COLUMN_ID + " " +
                "ORDER BY t." + DatabaseHelper.COLUMN_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Transaction transaction = cursorToTransaction(cursor);
                transaction.setProductName(cursor.getString(cursor.getColumnIndexOrThrow("product_name")));
                transactionList.add(transaction);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return transactionList;
    }

    // Get recent transactions
    public List<Transaction> getRecentTransactions(int limit) {
        List<Transaction> transactionList = new ArrayList<>();
        String query = "SELECT t.*, p." + DatabaseHelper.COLUMN_NAME + " as product_name " +
                "FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " t " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PRODUCTS + " p " +
                "ON t." + DatabaseHelper.COLUMN_PRODUCT_ID + " = p." + DatabaseHelper.COLUMN_ID + " " +
                "ORDER BY t." + DatabaseHelper.COLUMN_DATE + " DESC LIMIT ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(limit)});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Transaction transaction = cursorToTransaction(cursor);
                transaction.setProductName(cursor.getString(cursor.getColumnIndexOrThrow("product_name")));
                transactionList.add(transaction);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return transactionList;
    }

    // Get transactions by product ID
    public List<Transaction> getTransactionsByProduct(int productId) {
        List<Transaction> transactionList = new ArrayList<>();
        Cursor cursor = db.query(DatabaseHelper.TABLE_TRANSACTIONS,
                null,
                DatabaseHelper.COLUMN_PRODUCT_ID + " = ?",
                new String[]{String.valueOf(productId)},
                null, null, DatabaseHelper.COLUMN_DATE + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Transaction transaction = cursorToTransaction(cursor);
                transactionList.add(transaction);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return transactionList;
    }

    // Get transactions by date range
    public List<Transaction> getTransactionsByDateRange(String startDate, String endDate) {
        List<Transaction> transactionList = new ArrayList<>();
        String query = "SELECT t.*, p." + DatabaseHelper.COLUMN_NAME + " as product_name " +
                "FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " t " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PRODUCTS + " p " +
                "ON t." + DatabaseHelper.COLUMN_PRODUCT_ID + " = p." + DatabaseHelper.COLUMN_ID + " " +
                "WHERE t." + DatabaseHelper.COLUMN_DATE + " BETWEEN ? AND ? " +
                "ORDER BY t." + DatabaseHelper.COLUMN_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{startDate, endDate});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Transaction transaction = cursorToTransaction(cursor);
                transaction.setProductName(cursor.getString(cursor.getColumnIndexOrThrow("product_name")));
                transactionList.add(transaction);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return transactionList;
    }

    // Get transactions by type
    public List<Transaction> getTransactionsByType(String type) {
        List<Transaction> transactionList = new ArrayList<>();
        Cursor cursor = db.query(DatabaseHelper.TABLE_TRANSACTIONS,
                null,
                DatabaseHelper.COLUMN_TRANSACTION_TYPE + " = ?",
                new String[]{type},
                null, null, DatabaseHelper.COLUMN_DATE + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Transaction transaction = cursorToTransaction(cursor);
                transactionList.add(transaction);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return transactionList;
    }

    // Get today's transactions
    public List<Transaction> getTodayTransactions() {
        List<Transaction> transactionList = new ArrayList<>();
        String query = "SELECT t.*, p." + DatabaseHelper.COLUMN_NAME + " as product_name " +
                "FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " t " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PRODUCTS + " p " +
                "ON t." + DatabaseHelper.COLUMN_PRODUCT_ID + " = p." + DatabaseHelper.COLUMN_ID + " " +
                "WHERE DATE(t." + DatabaseHelper.COLUMN_DATE + ") = DATE('now') " +
                "ORDER BY t." + DatabaseHelper.COLUMN_DATE + " DESC";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Transaction transaction = cursorToTransaction(cursor);
                transaction.setProductName(cursor.getString(cursor.getColumnIndexOrThrow("product_name")));
                transactionList.add(transaction);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return transactionList;
    }

    // Get total stock-in quantity for a product
    public int getTotalStockIn(int productId) {
        String query = "SELECT SUM(" + DatabaseHelper.COLUMN_TRANSACTION_QUANTITY + ") " +
                "FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " " +
                "WHERE " + DatabaseHelper.COLUMN_PRODUCT_ID + " = ? AND " +
                DatabaseHelper.COLUMN_TRANSACTION_TYPE + " = 'in'";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(productId)});
        int total = 0;

        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getInt(0);
            cursor.close();
        }
        return total;
    }

    // Get total stock-out quantity for a product
    public int getTotalStockOut(int productId) {
        String query = "SELECT SUM(" + DatabaseHelper.COLUMN_TRANSACTION_QUANTITY + ") " +
                "FROM " + DatabaseHelper.TABLE_TRANSACTIONS + " " +
                "WHERE " + DatabaseHelper.COLUMN_PRODUCT_ID + " = ? AND " +
                DatabaseHelper.COLUMN_TRANSACTION_TYPE + " = 'out'";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(productId)});
        int total = 0;

        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getInt(0);
            cursor.close();
        }
        return total;
    }

    // Update a transaction
    public int updateTransaction(Transaction transaction) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TRANSACTION_QUANTITY, transaction.getQuantity());
        values.put(DatabaseHelper.COLUMN_NOTES, transaction.getNotes());

        return db.update(DatabaseHelper.TABLE_TRANSACTIONS, values,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(transaction.getId())});
    }

    // Delete transaction
    public int deleteTransaction(int transactionId) {
        return db.delete(DatabaseHelper.TABLE_TRANSACTIONS,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(transactionId)});
    }

    // Get total transactions count
    public int getTotalTransactionsCount() {
        String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_TRANSACTIONS;
        Cursor cursor = db.rawQuery(query, null);
        int count = 0;

        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    // Convert cursor to Transaction object
    private Transaction cursorToTransaction(Cursor cursor) {
        Transaction transaction = new Transaction();
        transaction.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
        transaction.setProductId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_ID)));
        transaction.setType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TRANSACTION_TYPE)));
        transaction.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TRANSACTION_QUANTITY)));
        transaction.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)));
        transaction.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTES)));
        transaction.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TRANSACTION_USER_ID)));

        return transaction;
    }
}
