package com.example.vikorspkapp.ui;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vikorspkapp.R;
import com.example.vikorspkapp.database.DBHelper;

import java.util.*;

public class PerhitunganVikorActivity extends AppCompatActivity {

    DBHelper dbHelper;
    SQLiteDatabase db;

    Button btnHitung;
    LinearLayout layoutHasil;
    TableLayout tableResult;

    double v = 0.5; // parameter kompromi

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perhitungan_vikor);

        btnHitung = findViewById(R.id.btnHitung);
        layoutHasil = findViewById(R.id.layoutHasil);
        tableResult = findViewById(R.id.tableResult);

        dbHelper = new DBHelper(this);
        db = dbHelper.getReadableDatabase();

        btnHitung.setOnClickListener(v -> hitungVikor());
    }

    private void hitungVikor() {
        layoutHasil.removeAllViews();
        tableResult.removeAllViews();

        Map<Integer, String> alternatifMap = new LinkedHashMap<>();
        Map<Integer, String> kriteriaMap = new LinkedHashMap<>();
        Map<Integer, String> tipeMap = new HashMap<>();
        Map<Integer, Double> bobotMap = new HashMap<>();

        // ambil data alternatif
        Cursor cAlt = db.rawQuery("SELECT * FROM alternatif", null);
        while (cAlt.moveToNext()) {
            alternatifMap.put(cAlt.getInt(0), cAlt.getString(1));
        }
        cAlt.close();

        // ambil data kriteria
        Cursor cKri = db.rawQuery("SELECT * FROM kriteria", null);
        while (cKri.moveToNext()) {
            int id = cKri.getInt(0);
            kriteriaMap.put(id, cKri.getString(1));
            tipeMap.put(id, cKri.getString(2));
            bobotMap.put(id, cKri.getDouble(3));
        }
        cKri.close();

        // bangun matriks keputusan
        Map<Integer, Map<Integer, Double>> matriks = new HashMap<>();
        for (Integer idAlt : alternatifMap.keySet()) {
            matriks.put(idAlt, new HashMap<>());
        }

        Cursor cNilai = db.rawQuery("SELECT * FROM nilai", null);
        while (cNilai.moveToNext()) {
            // PERBAIKAN DI SINI!
            int idKri = cNilai.getInt(1); // kolom ke-2 = id_kriteria
            int idAlt = cNilai.getInt(2); // kolom ke-3 = id_alternatif
            double val = cNilai.getDouble(3);
            if (matriks.containsKey(idAlt)) {
                matriks.get(idAlt).put(idKri, val);
            }
        }
        cNilai.close();

        // normalisasi: cari f* dan f-
        Map<Integer, Double> f_star = new HashMap<>();
        Map<Integer, Double> f_minus = new HashMap<>();

        for (Integer idKri : kriteriaMap.keySet()) {
            double max = Double.MIN_VALUE;
            double min = Double.MAX_VALUE;

            for (Integer idAlt : alternatifMap.keySet()) {
                double val = matriks.get(idAlt).get(idKri);
                max = Math.max(max, val);
                min = Math.min(min, val);
            }

            f_star.put(idKri, tipeMap.get(idKri).equals("benefit") ? max : min);
            f_minus.put(idKri, tipeMap.get(idKri).equals("benefit") ? min : max);
        }

        // hitung S dan R
        Map<Integer, Double> S = new HashMap<>();
        Map<Integer, Double> R = new HashMap<>();

        for (Integer idAlt : alternatifMap.keySet()) {
            double s_val = 0;
            double r_val = Double.MIN_VALUE;

            for (Integer idKri : kriteriaMap.keySet()) {
                double val = matriks.get(idAlt).get(idKri);
                double fPlus = f_star.get(idKri);
                double fMin = f_minus.get(idKri);
                double weight = bobotMap.get(idKri);

                double norm;
                if (fPlus == fMin) norm = 0;
                else norm = (tipeMap.get(idKri).equals("benefit") ?
                        (fPlus - val) / (fPlus - fMin) :
                        (val - fPlus) / (fMin - fPlus));

                double wNorm = weight * norm;
                s_val += wNorm;
                r_val = Math.max(r_val, wNorm);
            }

            S.put(idAlt, s_val);
            R.put(idAlt, r_val);
        }

        // hitung Q
        double Smin = Collections.min(S.values());
        double Smax = Collections.max(S.values());
        double Rmin = Collections.min(R.values());
        double Rmax = Collections.max(R.values());

        Map<Integer, Double> Q = new HashMap<>();
        for (Integer idAlt : alternatifMap.keySet()) {
            double q = 0;
            if (Smax != Smin && Rmax != Rmin) {
                q = v * ((S.get(idAlt) - Smin) / (Smax - Smin)) +
                        (1 - v) * ((R.get(idAlt) - Rmin) / (Rmax - Rmin));
            }
            Q.put(idAlt, q);
        }

        // urutkan berdasarkan Q
        List<Map.Entry<Integer, Double>> listQ = new ArrayList<>(Q.entrySet());
        listQ.sort(Map.Entry.comparingByValue());

        // Tampilkan hasil tabel
        int rank = 1;
        TableRow header = new TableRow(this);
        String[] head = {"Rank", "Alternatif", "Q", "S", "R"};
        for (String h : head) {
            TextView tv = new TextView(this);
            tv.setText(h);
            tv.setPadding(10, 10, 10, 10);
            tv.setBackgroundColor(0xFFCCCCCC);
            header.addView(tv);
        }
        tableResult.addView(header);

        for (Map.Entry<Integer, Double> entry : listQ) {
            int idAlt = entry.getKey();
            String nama = alternatifMap.get(idAlt);

            TableRow row = new TableRow(this);
            addCell(row, String.valueOf(rank));
            addCell(row, nama);
            addCell(row, String.format("%.4f", Q.get(idAlt)));
            addCell(row, String.format("%.4f", S.get(idAlt)));
            addCell(row, String.format("%.4f", R.get(idAlt)));
            tableResult.addView(row);

            rank++;
        }
    }

    private void addCell(TableRow row, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(10, 10, 10, 10);
        tv.setBackgroundColor(0xFFFFFFFF);
        row.addView(tv);
    }
}
