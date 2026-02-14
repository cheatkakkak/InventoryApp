package com.example.inventoryapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.inventoryapp.R;
import com.example.inventoryapp.model.Attendance;
import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    private Context context;
    private List<Attendance> attendanceList;
    private OnDeleteClickListener onDeleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(Attendance attendance);
    }

    public AttendanceAdapter(Context context, List<Attendance> attendanceList, OnDeleteClickListener onDeleteClickListener) {
        this.context = context;
        this.attendanceList = attendanceList;
        this.onDeleteClickListener = onDeleteClickListener;
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attendance, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        Attendance attendance = attendanceList.get(position);
        // TODO: Get employee name from user ID
        holder.tvEmployeeName.setText("Employee ID: " + attendance.getUserId());
        holder.tvCheckInTime.setText("Checked In: " + attendance.getCheckInTime());
        holder.tvCheckOutTime.setText("Checked Out: " + (attendance.getCheckOutTime() != null ? attendance.getCheckOutTime() : "Not yet"));

        holder.ivDeleteAttendance.setOnClickListener(v -> {
            if (onDeleteClickListener != null) {
                onDeleteClickListener.onDeleteClick(attendance);
            }
        });
    }

    @Override
    public int getItemCount() {
        return attendanceList.size();
    }

    public static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmployeeName, tvCheckInTime, tvCheckOutTime;
        ImageView ivDeleteAttendance;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmployeeName = itemView.findViewById(R.id.tvEmployeeName);
            tvCheckInTime = itemView.findViewById(R.id.tvCheckInTime);
            tvCheckOutTime = itemView.findViewById(R.id.tvCheckOutTime);
            ivDeleteAttendance = itemView.findViewById(R.id.ivDeleteAttendance);
        }
    }
}
