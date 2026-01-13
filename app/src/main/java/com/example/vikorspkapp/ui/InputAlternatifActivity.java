package com.example.vikorspkapp.ui;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vikorspkapp.R;
import com.example.vikorspkapp.database.DBHelper;

public class InputAlternatifActivity extends
        AppCompatActivity {

    EditText etNama;
    Button btnSimpan;
    LinearLayout layoutDaftar;

    DBHelper dbHelper;
    SQLiteDatabase db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_input_alternatif);

        etNama = findViewById(R.id.etNamaAlternatif);
        btnSimpan =
                findViewById(R.id.btnSimpanAlternatif);
        layoutDaftar =
                findViewById(R.id.layoutDaftarAlternatif);

        dbHelper = new DBHelper(this);
        db = dbHelper.getWritableDatabase();

        btnSimpan.setOnClickListener(v ->
                simpanAlternatif());

        tampilkanAlternatif();
    }

    private void simpanAlternatif() {
        String nama = etNama.getText().toString().trim();

        if (nama.isEmpty()) {
            Toast.makeText(this, "Nama alternatif tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues values = new ContentValues();
        values.put("nama", nama);
        db.insert("alternatif", null, values);

        Toast.makeText(this, "Alternatif disimpan",
                Toast.LENGTH_SHORT).show();
        etNama.setText("");

        tampilkanAlternatif();
    }

    private void tampilkanAlternatif() {
        layoutDaftar.removeAllViews();
        Cursor cursor = db.rawQuery("SELECT * FROM alternatif", null);

        while (cursor.moveToNext()) {
            String nama = cursor.getString(1);

            TextView tv = new TextView(this);
            tv.setText("- " + nama);
            layoutDaftar.addView(tv);
        }

        cursor.close();
    }
}
