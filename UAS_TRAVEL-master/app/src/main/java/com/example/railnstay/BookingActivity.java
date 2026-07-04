package com.example.railnstay;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Calendar;

public class BookingActivity extends AppCompatActivity {

    private TextView tvTotalHarga, tvHargaDewasaSatuan, tvHargaAnakSatuan;
    private Spinner spinnerDewasa, spinnerAnak, spinnerAsal, spinnerTujuan, spinnerKelas;
    private EditText etTanggal;
    private long totalHarga = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        tvTotalHarga = findViewById(R.id.tvTotalHarga);
        tvHargaDewasaSatuan = findViewById(R.id.tvHargaDewasaSatuan);
        tvHargaAnakSatuan = findViewById(R.id.tvHargaAnakSatuan);
        spinnerDewasa = findViewById(R.id.spinnerDewasa);
        spinnerAnak = findViewById(R.id.spinnerAnak);
        spinnerAsal = findViewById(R.id.spinnerAsal);
        spinnerTujuan = findViewById(R.id.spinnerTujuan);
        spinnerKelas = findViewById(R.id.spinnerKelas);
        etTanggal = findViewById(R.id.etTanggal);
        Button btnBooking = findViewById(R.id.btnBooking);
        ImageView btnBack = findViewById(R.id.btnBack);

        // Setup Spinner Kelas
        String[] kelasItems = new String[]{"-- Pilih Kelas --", "Ekonomi", "Bisnis", "Eksekutif"};
        ArrayAdapter<String> kelasAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, kelasItems);
        kelasAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerKelas.setAdapter(kelasAdapter);

        // Setup Spinner Jumlah
        Integer[] items = new Integer[]{0, 1, 2, 3, 4, 5};
        ArrayAdapter<Integer> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        spinnerDewasa.setAdapter(adapter);
        spinnerAnak.setAdapter(adapter);

        AdapterView.OnItemSelectedListener updatePriceListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                hitungHarga();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerKelas.setOnItemSelectedListener(updatePriceListener);
        spinnerDewasa.setOnItemSelectedListener(updatePriceListener);
        spinnerAnak.setOnItemSelectedListener(updatePriceListener);

        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
        if (etTanggal != null) {
            etTanggal.setOnClickListener(v -> {
                final Calendar c = Calendar.getInstance();
                new DatePickerDialog(this, (view, y, m, d) -> etTanggal.setText(d + "-" + (m + 1) + "-" + y), 
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
            });
        }

        if (btnBooking != null) {
            btnBooking.setOnClickListener(v -> {
                if (validateInput()) {
                    simpanData();
                    Toast.makeText(this, "Pemesanan Kereta Berhasil!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }
        resetHargaDisplay();
    }

    private void hitungHarga() {
        int hargaDewasa = 0;
        int hargaAnak = 0;
        
        String kelas = spinnerKelas.getSelectedItem().toString();
        if (kelas.equals("Ekonomi")) {
            hargaDewasa = 100000; hargaAnak = 50000;
        } else if (kelas.equals("Bisnis")) {
            hargaDewasa = 250000; hargaAnak = 125000;
        } else if (kelas.equals("Eksekutif")) {
            hargaDewasa = 500000; hargaAnak = 250000;
        } else {
            resetHargaDisplay();
            return;
        }

        DecimalFormat df = getFormatter();
        tvHargaDewasaSatuan.setText(df.format(hargaDewasa));
        tvHargaAnakSatuan.setText(df.format(hargaAnak));

        int d = (int) spinnerDewasa.getSelectedItem();
        int a = (int) spinnerAnak.getSelectedItem();
        totalHarga = (long) (d * hargaDewasa) + (long) (a * hargaAnak);
        tvTotalHarga.setText(df.format(totalHarga));
    }

    private void resetHargaDisplay() {
        if (tvHargaDewasaSatuan != null) tvHargaDewasaSatuan.setText("-");
        if (tvHargaAnakSatuan != null) tvHargaAnakSatuan.setText("-");
        if (tvTotalHarga != null) tvTotalHarga.setText("Rp 0");
        totalHarga = 0;
    }

    private DecimalFormat getFormatter() {
        DecimalFormat df = (DecimalFormat) DecimalFormat.getCurrencyInstance();
        DecimalFormatSymbols dfs = new DecimalFormatSymbols();
        dfs.setCurrencySymbol("Rp ");
        dfs.setGroupingSeparator('.');
        df.setDecimalFormatSymbols(dfs);
        return df;
    }

    private boolean validateInput() {
        if (spinnerKelas.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Silakan pilih kelas kereta", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etTanggal.getText().toString().isEmpty()) {
            Toast.makeText(this, "Pilih tanggal berangkat", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (totalHarga == 0) {
            Toast.makeText(this, "Pilih jumlah penumpang", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void simpanData() {
        SharedPreferences pref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = pref.edit();
        
        String detail = "Rute: " + spinnerAsal.getSelectedItem().toString() + " - " + spinnerTujuan.getSelectedItem() + 
                        "\nKelas: " + spinnerKelas.getSelectedItem().toString() +
                        "\nPenumpang: " + spinnerDewasa.getSelectedItem() + " Dewasa, " + spinnerAnak.getSelectedItem() + " Anak";
        
        ed.putBoolean("has_train_booking", true);
        ed.putString("train_booking_date", etTanggal.getText().toString());
        ed.putString("train_booking_detail", detail);
        ed.putString("train_booking_total", tvTotalHarga.getText().toString());
        
        // Key untuk memicu Notifikasi
        ed.putBoolean("train_booked", true); 
        ed.putString("notif_train_title", "Booking Kereta Berhasil!");
        ed.putString("notif_train_desc", "Tiket ke " + spinnerTujuan.getSelectedItem() + " (" + etTanggal.getText() + ") telah siap.");
        ed.apply();
    }
}