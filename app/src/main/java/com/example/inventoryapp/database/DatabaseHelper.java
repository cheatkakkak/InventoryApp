package com.example.inventoryapp.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Information
    public static final String DATABASE_NAME = "inventory.db";
    private static final int DATABASE_VERSION = 6; // Incremented version

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_PRODUCTS = "products";
    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String TABLE_ATTENDANCE = "attendance"; // New table

    // Common Column Names
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_CREATED_AT = "created_at";

    // Users Table Columns
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_ROLE = "role";
    public static final String COLUMN_FULL_NAME = "full_name";
    public static final String COLUMN_EMAIL = "email";

    // Products Table Columns
    public static final String COLUMN_PRODUCT_ID = "product_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_SKU = "sku";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_QUANTITY = "quantity";
    public static final String COLUMN_REORDER_POINT = "reorder_point";
    public static final String COLUMN_BARCODE = "barcode";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_PRICE = "price";
    public static final String COLUMN_SUPPLIER = "supplier";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_IMAGE_PATH = "image_path";

    // Transactions Table Columns
    public static final String COLUMN_TRANSACTION_ID = "transaction_id";
    public static final String COLUMN_TRANSACTION_PRODUCT_ID = "product_id";
    public static final String COLUMN_TRANSACTION_TYPE = "type";
    public static final String COLUMN_TRANSACTION_QUANTITY = "quantity";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_NOTES = "notes";
    public static final String COLUMN_TRANSACTION_USER_ID = "user_id";

    // Attendance Table Columns (New)
    public static final String COLUMN_ATTENDANCE_ID = "attendance_id";
    public static final String COLUMN_ATTENDANCE_USER_ID = "user_id";
    public static final String COLUMN_CHECK_IN_TIME = "check_in_time";
    public static final String COLUMN_CHECK_OUT_TIME = "check_out_time";

    // Create Users Table Query
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USERNAME + " TEXT UNIQUE NOT NULL,"
            + COLUMN_PASSWORD + " TEXT NOT NULL,"
            + COLUMN_ROLE + " TEXT DEFAULT 'staff',"
            + COLUMN_FULL_NAME + " TEXT,"
            + COLUMN_EMAIL + " TEXT,"
            + COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Create Products Table Query
    private static final String CREATE_TABLE_PRODUCTS = "CREATE TABLE " + TABLE_PRODUCTS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_NAME + " TEXT NOT NULL,"
            + COLUMN_SKU + " TEXT UNIQUE,"
            + COLUMN_CATEGORY + " TEXT,"
            + COLUMN_QUANTITY + " INTEGER DEFAULT 0,"
            + COLUMN_REORDER_POINT + " INTEGER DEFAULT 10,"
            + COLUMN_BARCODE + " TEXT UNIQUE,"
            + COLUMN_DESCRIPTION + " TEXT,"
            + COLUMN_PRICE + " REAL DEFAULT 0.0,"
            + COLUMN_SUPPLIER + " TEXT,"
            + COLUMN_LOCATION + " TEXT,"
            + COLUMN_IMAGE_PATH + " TEXT,"
            + COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
            + ")";

    // Create Transactions Table Query
    private static final String CREATE_TABLE_TRANSACTIONS = "CREATE TABLE " + TABLE_TRANSACTIONS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_TRANSACTION_PRODUCT_ID + " INTEGER NOT NULL,"
            + COLUMN_TRANSACTION_TYPE + " TEXT NOT NULL,"  // 'in' or 'out'
            + COLUMN_TRANSACTION_QUANTITY + " INTEGER NOT NULL,"
            + COLUMN_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
            + COLUMN_NOTES + " TEXT,"
            + COLUMN_TRANSACTION_USER_ID + " INTEGER,"
            + "FOREIGN KEY (" + COLUMN_TRANSACTION_PRODUCT_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + COLUMN_ID + "),"
            + "FOREIGN KEY (" + COLUMN_TRANSACTION_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")"
            + ")";

    // Create Attendance Table Query (New)
    private static final String CREATE_TABLE_ATTENDANCE = "CREATE TABLE " + TABLE_ATTENDANCE + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_ATTENDANCE_USER_ID + " INTEGER NOT NULL,"
            + COLUMN_CHECK_IN_TIME + " DATETIME NOT NULL,"
            + COLUMN_CHECK_OUT_TIME + " DATETIME,"
            + "FOREIGN KEY (" + COLUMN_ATTENDANCE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create tables
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_PRODUCTS);
        db.execSQL(CREATE_TABLE_TRANSACTIONS);
        db.execSQL(CREATE_TABLE_ATTENDANCE); // Create new table

        // Insert default admin user
        insertDefaultAdmin(db);

        // Insert sample data for testing
        insertSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        // Create tables again
        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            // Enable foreign key constraints
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    private void insertDefaultAdmin(SQLiteDatabase db) {
        // Default admin credentials
        String insertAdmin = "INSERT INTO " + TABLE_USERS + "("
                + COLUMN_USERNAME + ", " + COLUMN_PASSWORD + ", " + COLUMN_ROLE + ", " + COLUMN_FULL_NAME + ")"
                + " VALUES ('admin', 'admin123', 'admin', 'System Administrator')";
        db.execSQL(insertAdmin);
    }

    private void insertSampleData(SQLiteDatabase db) {
        // Insert sample users
        String[] sampleUsers = {
                "INSERT INTO " + TABLE_USERS + " (" + COLUMN_USERNAME + ", " + COLUMN_PASSWORD + ", " + COLUMN_ROLE + ", " + COLUMN_FULL_NAME + ", " + COLUMN_EMAIL + ")"
                        + " VALUES ('manager', 'manager123', 'manager', 'Store Manager', 'manager@store.com')",
                "INSERT INTO " + TABLE_USERS + " (" + COLUMN_USERNAME + ", " + COLUMN_PASSWORD + ", " + COLUMN_ROLE + ", " + COLUMN_FULL_NAME + ", " + COLUMN_EMAIL + ")"
                        + " VALUES ('cashier', 'cashier123', 'staff', 'Cashier', 'cashier@store.com')"
        };
        for (String query : sampleUsers) {
            db.execSQL(query);
        }

        // Insert sample products
        String[] sampleProducts = {
                "INSERT INTO " + TABLE_PRODUCTS + "(" + COLUMN_NAME + "," + COLUMN_SKU + "," + COLUMN_CATEGORY + ","
                        + COLUMN_QUANTITY + "," + COLUMN_REORDER_POINT + "," + COLUMN_PRICE + ") " +
                        "VALUES ('iPhone 14', 'SKU001', 'Electronics', 50, 10, 999.99)",

                "INSERT INTO " + TABLE_PRODUCTS + "(" + COLUMN_NAME + "," + COLUMN_SKU + "," + COLUMN_CATEGORY + ","
                        + COLUMN_QUANTITY + "," + COLUMN_REORDER_POINT + "," + COLUMN_PRICE + ") " +
                        "VALUES ('Samsung Galaxy S23', 'SKU002', 'Electronics', 30, 5, 899.99)",

                "INSERT INTO " + TABLE_PRODUCTS + "(" + COLUMN_NAME + "," + COLUMN_SKU + "," + COLUMN_CATEGORY + ","
                        + COLUMN_QUANTITY + "," + COLUMN_REORDER_POINT + "," + COLUMN_PRICE + ") " +
                        "VALUES ('Logitech Mouse', 'SKU003', 'Accessories', 100, 20, 29.99)"
        };

        for (String query : sampleProducts) {
            db.execSQL(query);
        }
    }
}
