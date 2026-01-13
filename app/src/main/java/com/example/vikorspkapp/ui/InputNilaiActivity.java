package com.example.vikorspkapp.ui;


import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vikorspkapp.R;
import com.example.vikorspkapp.database.DBHelper;

import java.util.ArrayList;
import java.util.HashMap;

public class InputNilaiActivity extends AppCompatActivity
{

    Spinner spinnerAlternatif, spinnerKriteria;
    EditText etNilai;
    Button btnSimpan;
    LinearLayout layoutDaftar;
    DBHelper dbHelper;
    SQLiteDatabase db;

    ArrayList<String> listAlternatif = new ArrayList<>();
    ArrayList<Integer> listIdAlternatif = new
            ArrayList<>();

    ArrayList<String> listKriteria = new ArrayList<>();
    ArrayList<Integer> listIdKriteria = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input_nilai);

        spinnerAlternatif =
                findViewById(R.id.spinnerAlternatif);
        spinnerKriteria =
                findViewById(R.id.spinnerKriteria);
        etNilai = findViewById(R.id.etNilai);
        btnSimpan = findViewById(R.id.btnSimpanNilai);
        layoutDaftar =
                findViewById(R.id.layoutDaftarNilai);

        dbHelper = new DBHelper(this);
        db = dbHelper.getWritableDatabase();

        loadSpinnerData();
        btnSimpan.setOnClickListener(v -> simpanNilai());
        tampilkanNilai();
    }

    private void loadSpinnerData() {
        listAlternatif.clear();
        listIdAlternatif.clear();
        Cursor alt = db.rawQuery("SELECT * FROM alternatif", null);
        while (alt.moveToNext()) {
            listIdAlternatif.add(alt.getInt(0));
            listAlternatif.add(alt.getString(1));
        }
        alt.close();

        ArrayAdapter<String> adapterAlt = new
                ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                listAlternatif);
        spinnerAlternatif.setAdapter(adapterAlt);

        listKriteria.clear();
        listIdKriteria.clear();
        Cursor kri = db.rawQuery("SELECT * FROM kriteria",
                null);
        while (kri.moveToNext()) {
            listIdKriteria.add(kri.getInt(0));
            listKriteria.add(kri.getString(1));
        }
        kri.close();

        ArrayAdapter<String> adapterKri = new
                ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                listKriteria);
        spinnerKriteria.setAdapter(adapterKri);
    }

    private void simpanNilai() {
        if (spinnerAlternatif.getSelectedItemPosition() == -1 || spinnerKriteria.getSelectedItemPosition() == -1) {
            Toast.makeText(this, "Pilih alternatif dan kriteria terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        String nilaiStr =
                etNilai.getText().toString().trim();
        if (nilaiStr.isEmpty()) {
            Toast.makeText(this, "Nilai tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        double nilai = Double.parseDouble(nilaiStr);
        int idAlt =
                listIdAlternatif.get(spinnerAlternatif.getSelectedItemPosition());
        int idKri =
                listIdKriteria.get(spinnerKriteria.getSelectedItemPosition
                        ());

        ContentValues values = new ContentValues();
        values.put("id_alternatif", idAlt);
        values.put("id_kriteria", idKri);
        values.put("nilai", nilai);

        // Cek jika data sudah ada, update, kalau tidakinsert
        Cursor cek = db.rawQuery("SELECT * FROM nilai WHERE id_alternatif=? AND id_kriteria=?", new
        String[]{String.valueOf(idAlt), String.valueOf(idKri)});
        if (cek.moveToFirst()) {
            db.update("nilai", values, "id_alternatif=? AND id_kriteria=?", new String[]{String.valueOf(idAlt),
            String.valueOf(idKri)});
        Toast.makeText(this, "Nilai diperbarui",
                Toast.LENGTH_SHORT).show();
    } else {
    db.insert("nilai", null, values);
    Toast.makeText(this, "Nilai disimpan",
            Toast.LENGTH_SHORT).show();
}
        cek.close();

        etNilai.setText("");
    tampilkanNilai();
}

    private void tampilkanNilai() {
        layoutDaftar.removeAllViews();
        String query = "SELECT a.nama, k.nama, n.nilai " + "FROM nilai n JOIN alternatif a ON n.id_alternatif = a.id " + "JOIN kriteria k ON n.id_kriteria = k.id " + "ORDER BY a.nama, k.nama";

        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            String alt = cursor.getString(0);
            String kri = cursor.getString(1);
            double val = cursor.getDouble(2);

            TextView tv = new TextView(this);
            tv.setText(alt + " | " + kri + " = " + val);
            layoutDaftar.addView(tv);
        }
        cursor.close();
    }
}
