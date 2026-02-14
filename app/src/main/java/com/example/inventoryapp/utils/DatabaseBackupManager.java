package com.example.inventoryapp.utils;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import android.widget.Toast;
import com.example.inventoryapp.database.DatabaseHelper;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DatabaseBackupManager {

    private Context context;
    private DatabaseHelper databaseHelper;

    public DatabaseBackupManager(Context context) {
        this.context = context;
        this.databaseHelper = new DatabaseHelper(context);
    }

    public boolean backupDatabase() {
        try {
            File dbFile = context.getDatabasePath(DatabaseHelper.DATABASE_NAME);

            if (!dbFile.exists()) {
                return false;
            }

            File backupDir = new File(context.getExternalFilesDir(null), "Backups");
            if (!backupDir.exists()) {
                backupDir.mkdirs();
            }

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File backupFile = new File(backupDir, "inventory_backup_" + timeStamp + ".db");

            copyFile(dbFile, backupFile);
            return true;

        } catch (IOException e) {
            Log.e("Backup", "Error: " + e.getMessage());
            return false;
        }
    }

    public boolean restoreDatabase(File backupFile) {
        try {
            if (!backupFile.exists()) return false;

            databaseHelper.close();

            File dbFile = context.getDatabasePath(DatabaseHelper.DATABASE_NAME);
            copyFile(backupFile, dbFile);

            databaseHelper.getWritableDatabase();
            return true;

        } catch (IOException e) {
            Log.e("Restore", "Error: " + e.getMessage());
            return false;
        }
    }

    private void copyFile(File source, File destination) throws IOException {
        try (FileChannel src = new FileInputStream(source).getChannel();
             FileChannel dst = new FileOutputStream(destination).getChannel()) {
            dst.transferFrom(src, 0, src.size());
        }
    }

    public File[] getAvailableBackups() {
        File backupDir = new File(context.getExternalFilesDir(null), "Backups");
        return backupDir.listFiles((dir, name) -> name.endsWith(".db"));
    }
}