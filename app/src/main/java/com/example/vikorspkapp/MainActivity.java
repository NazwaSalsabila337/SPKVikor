package com.example.vikorspkapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.vikorspkapp.ui.InputKriteriaActivity;
import com.example.vikorspkapp.ui.InputAlternatifActivity;
import com.example.vikorspkapp.ui.InputNilaiActivity;
import com.example.vikorspkapp.ui.PerhitunganVikorActivity;

public class MainActivity extends AppCompatActivity {

    Button btnKriteria, btnAlternatif, btnNilai, btnHitung;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnKriteria = findViewById(R.id.btnKriteria);
        btnAlternatif = findViewById(R.id.btnAlternatif);
        btnNilai = findViewById(R.id.btnNilai);
        btnHitung = findViewById(R.id.btnHitungVikor);
        btnKriteria.setOnClickListener(v ->
                startActivity(new Intent(this, InputKriteriaActivity.class)));
        btnAlternatif.setOnClickListener(v ->
                startActivity(new Intent(this, InputAlternatifActivity.class)));
        btnNilai.setOnClickListener(v -> startActivity(new
                Intent(this, InputNilaiActivity.class)));
        btnHitung.setOnClickListener(v ->
                startActivity(new Intent(this, PerhitunganVikorActivity.class)));
    }
}