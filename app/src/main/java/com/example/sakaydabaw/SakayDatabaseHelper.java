package com.example.sakaydabaw;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class SakayDatabaseHelper extends SQLiteOpenHelper {

    // Database Name & Version
    private static final String DATABASE_NAME = "sakay_davao.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_RIDES = "rides";

    // Users Table Columns
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_PASSWORD = "password";

    // Rides Table Columns
    public static final String COLUMN_RIDE_ID = "ride_id";
    public static final String COLUMN_RIDER_ID = "rider_id";
    public static final String COLUMN_ORIGIN = "origin";
    public static final String COLUMN_DESTINATION = "destination";
    public static final String COLUMN_FARE = "fare";
    public static final String COLUMN_STATUS = "status";

    public SakayDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Automatically creates the Users table when the app runs
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT, "
                + COLUMN_PHONE + " TEXT UNIQUE, "
                + COLUMN_PASSWORD + " TEXT)";
        db.execSQL(CREATE_USERS_TABLE);

        // Automatically creates the Rides table
        String CREATE_RIDES_TABLE = "CREATE TABLE " + TABLE_RIDES + "("
                + COLUMN_RIDE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_RIDER_ID + " INTEGER, "
                + COLUMN_ORIGIN + " TEXT, "
                + COLUMN_DESTINATION + " TEXT, "
                + COLUMN_FARE + " REAL, "
                + COLUMN_STATUS + " TEXT)";
        db.execSQL(CREATE_RIDES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RIDES);
        onCreate(db);
    }

    // --- Sign Up Method ---
    public boolean registerUser(String name, String phone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1; // returns true if registration succeeded
    }

    // --- Login Method ---
    public boolean checkUserLogin(String phone, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_PHONE + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{phone, password},
                null, null, null);

        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    // --- Retrieve User Data for Profile ---
    public Cursor getUserDetails(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID, COLUMN_NAME, COLUMN_PHONE},
                COLUMN_PHONE + "=?",
                new String[]{phone},
                null, null, null);
    }

    // --- Save Ride Data ---
    public boolean saveRide(int riderId, String origin, String destination, double fare, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RIDER_ID, riderId);
        values.put(COLUMN_ORIGIN, origin);
        values.put(COLUMN_DESTINATION, destination);
        values.put(COLUMN_FARE, fare);
        values.put(COLUMN_STATUS, status);

        long result = db.insert(TABLE_RIDES, null, values);
        db.close();
        return result != -1;
    }
}