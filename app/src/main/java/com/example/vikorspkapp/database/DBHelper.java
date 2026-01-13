package com.example.vikorspkapp.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "spk_vikor.db";
    public static final int DB_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE kriteria(id INTEGER PRIMARY KEY AUTOINCREMENT, nama TEXT, bobot REAL, tipe TEXT)");
        db.execSQL("CREATE TABLE alternatif(id INTEGER PRIMARY KEY AUTOINCREMENT, nama TEXT)");
        db.execSQL("CREATE TABLE nilai(id INTEGER PRIMARY KEY AUTOINCREMENT, id_kriteria INTEGER, id_alternatif INTEGER, nilai REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS kriteria");
        db.execSQL("DROP TABLE IF EXISTS alternatif");
        db.execSQL("DROP TABLE IF EXISTS nilai");
        onCreate(db);
    }
}
