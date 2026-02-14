package com.example.inventoryapp.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.core.widget.NestedScrollView;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventoryapp.R;
import com.example.inventoryapp.adapter.TransactionAdapter;
import com.example.inventoryapp.dao.TransactionDao;
import com.example.inventoryapp.dao.UserDao;
import com.example.inventoryapp.model.Transaction;
import com.example.inventoryapp.model.User;
import com.example.inventoryapp.viewmodel.DashboardViewModel;
import com.google.android.material.navigation.NavigationView;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, TransactionAdapter.OnTransactionDeleteListener, TransactionAdapter.OnTransactionEditListener {

    private DashboardViewModel dashboardViewModel;
    private TransactionAdapter transactionAdapter;
    private TextView tvTotalProducts, tvLowStock, tvTotalStockValue, tvTodayTransactions, tvTotalCategories;
    private UserDao userDao;
    private TransactionDao transactionDao;
    private User currentUser;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        userDao = new UserDao(this);
        userDao.open();
        currentUser = userDao.getUserByUsername("admin");
        userDao.close();

        if (currentUser == null || (!currentUser.getRole().equals("admin") && !currentUser.getRole().equals("manager"))) {
            Intent intent = new Intent(this, EmployeeDashboardActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        Log.d("DashboardActivity", "Dashboard opened successfully!");
        Toast.makeText(this, "Welcome to Dashboard!", Toast.LENGTH_LONG).show();

        try {
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);

            drawerLayout = findViewById(R.id.drawer_layout);
            NavigationView navigationView = findViewById(R.id.nav_view);
            navigationView.setNavigationItemSelectedListener(this);

            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                    R.string.navigation_drawer_open, R.string.navigation_drawer_close);
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();

            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                        drawerLayout.closeDrawer(GravityCompat.START);
                    } else {
                        if (isEnabled()) {
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                }
            });

            tvTotalProducts = findViewById(R.id.tvTotalProducts);
            tvLowStock = findViewById(R.id.tvLowStock);
            tvTotalStockValue = findViewById(R.id.tvTotalStockValue);
            tvTodayTransactions = findViewById(R.id.tvTodayTransactions);
            tvTotalCategories = findViewById(R.id.tvTotalCategories);
            RecyclerView rvRecentTransactions = findViewById(R.id.rvRecentTransactions);

            rvRecentTransactions.setLayoutManager(new LinearLayoutManager(this));

            transactionDao = new TransactionDao(this);

            dashboardViewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

            dashboardViewModel.getDashboardStats().observe(this, dashboardStats -> {
                if (dashboardStats != null) {
                    tvTotalProducts.setText(String.valueOf(dashboardStats.getTotalProducts()));
                    tvLowStock.setText(String.valueOf(dashboardStats.getLowStockCount()));
                    tvTotalStockValue.setText(dashboardStats.getFormattedStockValue());
                    tvTodayTransactions.setText(String.valueOf(dashboardStats.getTodayTransactions()));
                    tvTotalCategories.setText(String.valueOf(dashboardStats.getTotalCategories()));
                }
            });

            dashboardViewModel.getRecentTransactions().observe(this, transactions -> {
                if (transactions != null) {
                    transactionAdapter = new TransactionAdapter(this, transactions, this, this);
                    rvRecentTransactions.setAdapter(transactionAdapter);
                }
            });

            setupCardClickListeners();

            Log.d("DashboardActivity", "Dashboard setup completed");
        } catch (Exception e) {
            Log.e("DashboardActivity", "Error: " + e.getMessage(), e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupCardClickListeners() {
        findViewById(R.id.cardViewProducts).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProductListActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.cardAddProduct).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, AddProductActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.cardScanBarcode).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, BarcodeScannerActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.cardStockIn).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, StockInActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.cardStockOut).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, StockOutActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.cardReports).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ReportGenerationActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.cardAttendanceHistory).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, AttendanceHistoryActivity.class);
            startActivity(intent);
        });

        // Summary card clicks
        findViewById(R.id.summaryCardTotalProducts).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProductListActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.summaryCardLowStock).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProductListActivity.class);
            intent.putExtra("FILTER", "LOW_STOCK");
            startActivity(intent);
        });

        findViewById(R.id.summaryCardTodaysTransactions).setOnClickListener(v -> {
            NestedScrollView nestedScrollView = findViewById(R.id.nestedScrollView);
            RecyclerView rvRecentTransactions = findViewById(R.id.rvRecentTransactions);
            nestedScrollView.smoothScrollTo(0, rvRecentTransactions.getTop());
        });

        findViewById(R.id.summaryCardTotalCategories).setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProductListActivity.class);
            intent.putExtra("FILTER", "CATEGORIES");
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        } else if (id == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        dashboardViewModel.refreshData();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Intent intent;
        int id = item.getItemId();

        if (id == R.id.nav_dashboard) {
            // Already in Dashboard
        } else if (id == R.id.nav_products) {
            intent = new Intent(this, ProductListActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_stock_in) {
            intent = new Intent(this, StockInActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_stock_out) {
            intent = new Intent(this, StockOutActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_reports) {
            intent = new Intent(this, ReportGenerationActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_logout) {
            intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onTransactionDeleted(Transaction transaction) {
        transactionDao.open();
        transactionDao.deleteTransaction(transaction.getId());
        transactionDao.close();
        dashboardViewModel.refreshData();
        Toast.makeText(this, "Transaction deleted", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onTransactionEdited(Transaction transaction) {
        Intent intent;
        if ("in".equalsIgnoreCase(transaction.getType())) {
            intent = new Intent(this, StockInActivity.class);
        } else {
            intent = new Intent(this, StockOutActivity.class);
        }
        intent.putExtra("transaction_id", transaction.getId());
        startActivity(intent);
    }
}
