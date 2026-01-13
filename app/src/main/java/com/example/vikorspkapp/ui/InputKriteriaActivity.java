package com.example.vikorspkapp.ui;


import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.vikorspkapp.R;
import com.example.vikorspkapp.database.DBHelper;

public class InputKriteriaActivity extends
        AppCompatActivity {
    EditText etNama, etBobot;
    RadioGroup rgTipe;
    Button btnSimpan;
    LinearLayout layoutDaftar;

    DBHelper dbHelper;
    SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input_kriteria);

        etNama = findViewById(R.id.etNamaKriteria);
        etBobot = findViewById(R.id.etBobot);
        rgTipe = findViewById(R.id.rgTipe);
        btnSimpan = findViewById(R.id.btnSimpan);
        layoutDaftar = findViewById(R.id.layoutDaftar);

        dbHelper = new DBHelper(this);
        db = dbHelper.getWritableDatabase();

        btnSimpan.setOnClickListener(v ->
                simpanKriteria());

        tampilkanKriteria();
    }

    private void simpanKriteria() {
        String nama = etNama.getText().toString().trim();
        String bobotStr =
                etBobot.getText().toString().trim();
        int selectedId = rgTipe.getCheckedRadioButtonId();

        if (nama.isEmpty() || bobotStr.isEmpty() ||
                selectedId == -1) {
            Toast.makeText(this, "Semua kolom wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        double bobot = Double.parseDouble(bobotStr);
        String tipe = (selectedId == R.id.rbBenefit) ?
                "benefit" : "cost";

        ContentValues values = new ContentValues();
        values.put("nama", nama);
        values.put("bobot", bobot);
        values.put("tipe", tipe);
        db.insert("kriteria", null, values);
        Toast.makeText(this, "Kriteria disimpan",
                Toast.LENGTH_SHORT).show();
        etNama.setText("");
        etBobot.setText("");
        rgTipe.clearCheck();

        tampilkanKriteria();
    }

    private void tampilkanKriteria() {
        layoutDaftar.removeAllViews();
        Cursor cursor = db.rawQuery("SELECT * FROM kriteria", null);

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String nama = cursor.getString(1);
            double bobot = cursor.getDouble(2);
            String tipe = cursor.getString(3);

            TextView tv = new TextView(this);
            tv.setText("- " + nama + " | Bobot: " + bobot
                    + " | Tipe: " + tipe);
            layoutDaftar.addView(tv);
        }
        cursor.close();
    }
}
