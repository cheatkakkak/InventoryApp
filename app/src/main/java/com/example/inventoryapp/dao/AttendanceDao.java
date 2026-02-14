package com.example.inventoryapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.inventoryapp.database.DatabaseHelper;
import com.example.inventoryapp.model.Attendance;

import java.util.ArrayList;
import java.util.List;

public class AttendanceDao {

    private SQLiteDatabase db;
    private DatabaseHelper dbHelper;

    public AttendanceDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    public long addCheckIn(int userId, String checkInTime) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_ATTENDANCE_USER_ID, userId);
        values.put(DatabaseHelper.COLUMN_CHECK_IN_TIME, checkInTime);
        return db.insert(DatabaseHelper.TABLE_ATTENDANCE, null, values);
    }

    public int addCheckOut(long attendanceId, String checkOutTime) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_CHECK_OUT_TIME, checkOutTime);
        return db.update(DatabaseHelper.TABLE_ATTENDANCE, values, DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(attendanceId)});
    }

    public List<Attendance> getAllAttendance() {
        List<Attendance> attendanceList = new ArrayList<>();
        Cursor cursor = db.query(DatabaseHelper.TABLE_ATTENDANCE, null, null, null, null, null, DatabaseHelper.COLUMN_CHECK_IN_TIME + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                attendanceList.add(cursorToAttendance(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return attendanceList;
    }

    public int deleteAttendance(int id) {
       return db.delete(DatabaseHelper.TABLE_ATTENDANCE, DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    private Attendance cursorToAttendance(Cursor cursor) {
        Attendance attendance = new Attendance();
        attendance.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)));
        attendance.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ATTENDANCE_USER_ID)));
        attendance.setCheckInTime(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CHECK_IN_TIME)));
        attendance.setCheckOutTime(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CHECK_OUT_TIME)));
        return attendance;
    }
}
