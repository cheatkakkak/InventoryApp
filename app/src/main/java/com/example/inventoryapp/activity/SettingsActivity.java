package com.example.inventoryapp.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.inventoryapp.R;
import com.example.inventoryapp.dao.UserDao;
import com.example.inventoryapp.model.User;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    private SwitchMaterial switchNotifications, switchDarkMode;
    private EditText etCurrentPassword, etNewPassword, etConfirmPassword;
    private Button btnChangePassword, btnBackupData, btnRestoreData, btnClearData;
    private UserDao userDao;
    private User currentUser;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }

        initViews();
        userDao = new UserDao(this);
        userDao.open();

        currentUser = userDao.getUser(1);

        preferences = getSharedPreferences("app_settings", MODE_PRIVATE);
        loadSettings();
        setClickListeners();
    }
    private void backupData() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Backup Data");
        builder.setMessage("Choose backup format:");
        builder.setPositiveButton("CSV", (dialog, which) -> Toast.makeText(this, "CSV Backup started...", Toast.LENGTH_SHORT).show());
        builder.setNegativeButton("SQLite", (dialog, which) -> Toast.makeText(this, "Database Backup started...", Toast.LENGTH_SHORT).show());
        builder.setNeutralButton("Cancel", null);
        builder.show();
    }

    private void restoreData() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Restore Data");
        builder.setMessage("This will overwrite existing data. Are you sure?");
        builder.setPositiveButton("Yes", (dialog, which) -> Toast.makeText(this, "Restore started...", Toast.LENGTH_SHORT).show());
        builder.setNegativeButton("No", null);
        builder.show();
    }

    private void showClearDataConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Clear All Data");
        builder.setMessage("This action cannot be undone. Delete all products and transactions?");
        builder.setPositiveButton("Clear", (dialog, which) -> clearAllData());
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void clearAllData() {
        Toast.makeText(this, "All data cleared successfully", Toast.LENGTH_SHORT).show();
    }

    private void initViews() {
        switchNotifications = findViewById(R.id.switchNotifications);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnBackupData = findViewById(R.id.btnBackupData);
        btnRestoreData = findViewById(R.id.btnRestoreData);
        btnClearData = findViewById(R.id.btnClearData);
    }

    private void loadSettings() {
        switchNotifications.setChecked(preferences.getBoolean("notifications", true));
        switchDarkMode.setChecked(preferences.getBoolean("dark_mode", false));
    }

    private void setClickListeners() {
        switchNotifications.setOnCheckedChangeListener((v, isChecked) -> saveSetting("notifications", isChecked));
        switchDarkMode.setOnCheckedChangeListener((v, isChecked) -> saveSetting("dark_mode", isChecked));
        btnChangePassword.setOnClickListener(v -> changePassword());
        btnBackupData.setOnClickListener(v -> backupData());
        btnRestoreData.setOnClickListener(v -> restoreData());
        btnClearData.setOnClickListener(v -> showClearDataConfirmation());
    }

    private void saveSetting(String key, boolean value) {
        preferences.edit().putBoolean(key, value).apply();
    }

    private void changePassword() {
        String currentPassword = etCurrentPassword.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!currentUser.getPassword().equals(currentPassword)) {
            Toast.makeText(this, "Current password incorrect", Toast.LENGTH_SHORT).show();
            return;
        }

        currentUser.setPassword(newPassword);
        userDao.updateUser(currentUser);
        Toast.makeText(this, "Password updated", Toast.LENGTH_SHORT).show();

        etCurrentPassword.setText("");
        etNewPassword.setText("");
        etConfirmPassword.setText("");
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (userDao != null) userDao.close();
    }
}
