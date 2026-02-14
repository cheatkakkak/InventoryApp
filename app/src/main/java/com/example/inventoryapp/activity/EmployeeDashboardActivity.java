package com.example.inventoryapp.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.inventoryapp.R;
import com.example.inventoryapp.dao.AttendanceDao;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EmployeeDashboardActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "EmployeeCheckInPrefs";
    private static final String PREF_CHECKED_IN = "checkedIn";
    private static final String PREF_CHECK_IN_TIME = "checkInTime";
    private static final String PREF_ATTENDANCE_ID = "attendanceId";

    private TextView tvCurrentStatus;
    private TextView tvCheckInTime;
    private Button btnCheckIn, btnCheckOut, btnAddProduct, btnManageProducts;
    private TextView tvWorkingHours, tvBreakTime, tvOvertime;
    private Date checkInDate;
    private SharedPreferences sharedPreferences;
    private AttendanceDao attendanceDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.employee_dashboard);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        attendanceDao = new AttendanceDao(this);

        tvCurrentStatus = findViewById(R.id.tvCurrentStatus);
        tvCheckInTime = findViewById(R.id.tvCheckInTime);
        btnCheckIn = findViewById(R.id.btnCheckIn);
        btnCheckOut = findViewById(R.id.btnCheckOut);
        btnAddProduct = findViewById(R.id.btnAddProduct);
        btnManageProducts = findViewById(R.id.btnManageProducts);
        tvWorkingHours = findViewById(R.id.tvWorkingHours);
        tvBreakTime = findViewById(R.id.tvBreakTime);
        tvOvertime = findViewById(R.id.tvOvertime);

        restoreState();

        btnCheckIn.setOnClickListener(v -> checkIn());

        btnCheckOut.setOnClickListener(v -> checkOut());

        btnAddProduct.setOnClickListener(v -> {
            Intent intent = new Intent(EmployeeDashboardActivity.this, AddProductActivity.class);
            startActivity(intent);
        });

        btnManageProducts.setOnClickListener(v -> {
            Intent intent = new Intent(EmployeeDashboardActivity.this, ProductListActivity.class);
            intent.putExtra("user_role", "employee");
            startActivity(intent);
        });
    }

    private void checkIn() {
        String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        checkInDate = new Date();
        // TODO: Replace with actual employee ID
        int employeeId = 1;
        attendanceDao.open();
        long attendanceId = attendanceDao.addCheckIn(employeeId, currentTime);
        attendanceDao.close();

        tvCheckInTime.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkInDate));
        tvCurrentStatus.setText(getString(R.string.checked_in));
        btnCheckIn.setEnabled(false);
        btnCheckOut.setEnabled(true);

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(PREF_CHECKED_IN, true);
        editor.putLong(PREF_CHECK_IN_TIME, checkInDate.getTime());
        editor.putLong(PREF_ATTENDANCE_ID, attendanceId);
        editor.apply();

        clearSummary();
    }

    private void checkOut() {
        if (checkInDate == null) { 
            return;
        }

        String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        long attendanceId = sharedPreferences.getLong(PREF_ATTENDANCE_ID, -1);
        if (attendanceId != -1) {
            attendanceDao.open();
            attendanceDao.addCheckOut(attendanceId, currentTime);
            attendanceDao.close();
        }

        updateSummary(new Date());

        tvCheckInTime.setText(getString(R.string.time_placeholder));
        tvCurrentStatus.setText(getString(R.string.checked_out));
        btnCheckIn.setEnabled(true);
        btnCheckOut.setEnabled(false);

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(PREF_CHECKED_IN);
        editor.remove(PREF_CHECK_IN_TIME);
        editor.remove(PREF_ATTENDANCE_ID);
        editor.apply();
    }

    private void restoreState() {
        boolean isCheckedIn = sharedPreferences.getBoolean(PREF_CHECKED_IN, false);
        if (isCheckedIn) {
            long checkInTime = sharedPreferences.getLong(PREF_CHECK_IN_TIME, 0);
            checkInDate = new Date(checkInTime);

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            tvCheckInTime.setText(sdf.format(checkInDate));
            tvCurrentStatus.setText(getString(R.string.checked_in));
            btnCheckIn.setEnabled(false);
            btnCheckOut.setEnabled(true);

            updateSummary(new Date());

        } else {
            btnCheckOut.setEnabled(false);
            clearSummary();
        }
    }

    private void updateSummary(Date checkOutDate) {
        if (checkInDate == null) {
            clearSummary();
            return;
        }
        long diff = checkOutDate.getTime() - checkInDate.getTime();
        long totalMinutes = diff / (60 * 1000);
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;

        tvWorkingHours.setText(getString(R.string.working_hours_format, hours, minutes));
        tvBreakTime.setText(getString(R.string.zero_minutes));
        tvOvertime.setText(getString(R.string.zero_hours));
    }

    private void clearSummary() {
        tvWorkingHours.setText(getString(R.string.zero_hours));
        tvBreakTime.setText(getString(R.string.zero_minutes));
        tvOvertime.setText(getString(R.string.zero_hours));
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
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (attendanceDao != null) {
            attendanceDao.close();
        }
    }
}
