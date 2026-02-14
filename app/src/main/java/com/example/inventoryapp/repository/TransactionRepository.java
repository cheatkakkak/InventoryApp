package com.example.inventoryapp.repository;

import android.content.Context;
import com.example.inventoryapp.dao.TransactionDao;
import com.example.inventoryapp.model.Transaction;
import java.util.List;

public class TransactionRepository {
    private TransactionDao transactionDao;

    public TransactionRepository(Context context) {
        transactionDao = new TransactionDao(context);
    }

    public void open() {
        transactionDao.open();
    }

    public void close() {
        transactionDao.close();
    }

    // Transaction operations
    public long addTransaction(Transaction transaction) {
        return transactionDao.addTransaction(transaction);
    }

    public Transaction getTransaction(int id) {
        return transactionDao.getTransaction(id);
    }

    public List<Transaction> getAllTransactions() {
        return transactionDao.getAllTransactions();
    }

    public List<Transaction> getTransactionsByProduct(int productId) {
        return transactionDao.getTransactionsByProduct(productId);
    }

    public List<Transaction> getTransactionsByDateRange(String startDate, String endDate) {
        return transactionDao.getTransactionsByDateRange(startDate, endDate);
    }

    public List<Transaction> getTransactionsByType(String type) {
        return transactionDao.getTransactionsByType(type);
    }

    public List<Transaction> getTodayTransactions() {
        return transactionDao.getTodayTransactions();
    }

    public List<Transaction> getRecentTransactions(int limit) {
        List<Transaction> allTransactions = getAllTransactions();
        if (allTransactions.size() > limit) {
            return allTransactions.subList(0, limit);
        }
        return allTransactions;
    }

    public int deleteTransaction(int transactionId) {
        return transactionDao.deleteTransaction(transactionId);
    }

    // Statistics
    public int getTotalStockIn(int productId) {
        return transactionDao.getTotalStockIn(productId);
    }

    public int getTotalStockOut(int productId) {
        return transactionDao.getTotalStockOut(productId);
    }

    public int getTotalTransactionsCount() {
        return transactionDao.getTotalTransactionsCount();
    }

    // Get transaction summary
    public TransactionSummary getTransactionSummary(String startDate, String endDate) {
        List<Transaction> transactions = getTransactionsByDateRange(startDate, endDate);
        TransactionSummary summary = new TransactionSummary();

        for (Transaction transaction : transactions) {
            if ("in".equals(transaction.getType())) {
                summary.totalStockIn += transaction.getQuantity();
            } else {
                summary.totalStockOut += transaction.getQuantity();
            }
        }

        summary.totalTransactions = transactions.size();
        return summary;
    }

    public int getTodayTransactionCount() {
        return getTodayTransactions().size();
    }

    public static class TransactionSummary {
        public int totalStockIn = 0;
        public int totalStockOut = 0;
        public int totalTransactions = 0;

        public int getNetChange() {
            return totalStockIn - totalStockOut;
        }
    }
}