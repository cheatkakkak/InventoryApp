package com.example.inventoryapp.activity;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.inventoryapp.R;
import com.example.inventoryapp.adapter.AttendanceAdapter;
import com.example.inventoryapp.dao.AttendanceDao;
import com.example.inventoryapp.model.Attendance;
import java.util.List;

public class AttendanceHistoryActivity extends AppCompatActivity implements AttendanceAdapter.OnDeleteClickListener {

    private RecyclerView recyclerView;
    private AttendanceAdapter adapter;
    private AttendanceDao attendanceDao;
    private List<Attendance> attendanceList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_history);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        attendanceDao = new AttendanceDao(this);
        attendanceDao.open();

        attendanceList = attendanceDao.getAllAttendance();
        adapter = new AttendanceAdapter(this, attendanceList, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onDeleteClick(Attendance attendance) {
        new Thread(() -> {
            int deletedRows = attendanceDao.deleteAttendance(attendance.getId());
            runOnUiThread(() -> {
                if (deletedRows > 0) {
                    attendanceList.remove(attendance);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Attendance record deleted", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to delete attendance record", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (attendanceDao != null) {
            attendanceDao.close();
        }
    }
}
