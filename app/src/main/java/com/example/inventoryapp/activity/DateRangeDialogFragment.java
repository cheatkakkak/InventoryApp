package com.example.inventoryapp.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.example.inventoryapp.R;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateRangeDialogFragment extends DialogFragment {

    private Date startDate, endDate;
    private OnDateRangeSelectedListener listener;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    public interface OnDateRangeSelectedListener {
        void onDateRangeSelected(Date start, Date end);
    }

    public DateRangeDialogFragment(Date start, Date end) {
        this.startDate = start;
        this.endDate = end;
    }

    public void setOnDateRangeSelectedListener(OnDateRangeSelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_date_range, container, false);

        TextView tvStart = view.findViewById(R.id.tvStartDate);
        TextView tvEnd = view.findViewById(R.id.tvEndDate);
        Button btnApply = view.findViewById(R.id.btnApply);

        tvStart.setText(sdf.format(startDate));
        tvEnd.setText(sdf.format(endDate));

        tvStart.setOnClickListener(v -> showDatePicker(startDate, d -> {
            startDate = d;
            tvStart.setText(sdf.format(startDate));
        }));

        tvEnd.setOnClickListener(v -> showDatePicker(endDate, d -> {
            endDate = d;
            tvEnd.setText(sdf.format(endDate));
        }));

        btnApply.setOnClickListener(v -> {
            if (listener != null) listener.onDateRangeSelected(startDate, endDate);
            dismiss();
        });

        return view;
    }

    private void showDatePicker(Date initialDate, OnDateSetListener dateListener) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(initialDate);

        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                (view, year, month, dayOfMonth) -> {
                    cal.set(Calendar.YEAR, year);
                    cal.set(Calendar.MONTH, month);
                    cal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    dateListener.onDateSet(cal.getTime());
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private interface OnDateSetListener {
        void onDateSet(Date date);
    }
}