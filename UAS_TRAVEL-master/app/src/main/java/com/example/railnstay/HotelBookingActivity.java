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

public class HotelBookingActivity extends AppCompatActivity {

    private TextView tvTotalHarga, tvHargaKamarSatuan;
    private Spinner spinnerHotel, spinnerKamar, spinnerMalam;
    private EditText etCheckIn;
    private long totalHarga = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_booking);

        tvTotalHarga = findViewById(R.id.tvTotalHargaHotel);
        tvHargaKamarSatuan = findViewById(R.id.tvHargaKamarSatuan);
        spinnerHotel = findViewById(R.id.spinnerHotel);
        spinnerKamar = findViewById(R.id.spinnerKamar);
        spinnerMalam = findViewById(R.id.spinnerMalam);
        etCheckIn = findViewById(R.id.etCheckIn);
        Button btnBookHotel = findViewById(R.id.btnBookHotel);
        ImageView btnBack = findViewById(R.id.btnBack);

        // Setup Spinners
        setupSpinner(spinnerHotel, new String[]{"Grand Rail Hotel", "Stay Inn", "Luxury Palace", "Budget Stay"});
        
        String[] roomTypes = new String[]{"-- Pilih Kamar --", "Standard Room", "Deluxe Room", "Suite", "Family Room"};
        setupSpinner(spinnerKamar, roomTypes);
        
        setupSpinner(spinnerMalam, new Integer[]{1, 2, 3, 4, 5, 6, 7});

        AdapterView.OnItemSelectedListener priceListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                hitungHarga();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerKamar.setOnItemSelectedListener(priceListener);
        spinnerMalam.setOnItemSelectedListener(priceListener);

        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        if (etCheckIn != null) {
            etCheckIn.setOnClickListener(v -> {
                final Calendar c = Calendar.getInstance();
                new DatePickerDialog(this, (view, y, m, d) -> etCheckIn.setText(d + "-" + (m + 1) + "-" + y), 
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
            });
        }

        if (btnBookHotel != null) {
            btnBookHotel.setOnClickListener(v -> {
                if (validateInput()) {
                    simpanBooking();
                    Toast.makeText(this, "Booking Hotel Berhasil!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }
        
        resetHargaDisplay();
    }

    private void hitungHarga() {
        int hargaPerMalam = 0;
        String tipe = spinnerKamar.getSelectedItem().toString();
        
        switch (tipe) {
            case "Standard Room": hargaPerMalam = 350000; break;
            case "Deluxe Room": hargaPerMalam = 550000; break;
            case "Suite": hargaPerMalam = 950000; break;
            case "Family Room": hargaPerMalam = 750000; break;
            default:
                resetHargaDisplay();
                return;
        }

        DecimalFormat df = getFormatter();
        tvHargaKamarSatuan.setText(df.format(hargaPerMalam));

        int jmlMalam = (int) spinnerMalam.getSelectedItem();
        totalHarga = (long) hargaPerMalam * jmlMalam;
        tvTotalHarga.setText(df.format(totalHarga));
    }

    private void resetHargaDisplay() {
        tvHargaKamarSatuan.setText("-");
        tvTotalHarga.setText("Rp 0");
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
        if (spinnerKamar.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Silakan pilih tipe kamar", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etCheckIn.getText().toString().isEmpty()) {
            Toast.makeText(this, "Pilih tanggal check-in", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void setupSpinner(Spinner spinner, Object[] items) {
        ArrayAdapter<Object> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void simpanBooking() {
        SharedPreferences pref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = pref.edit();

        String detail = "Hotel: " + spinnerHotel.getSelectedItem().toString() + 
                        "\nTipe: " + spinnerKamar.getSelectedItem().toString() + 
                        "\nDurasi: " + spinnerMalam.getSelectedItem().toString() + " Malam";
        
        // Simpan Data Riwayat
        ed.putBoolean("has_hotel_booking", true);
        ed.putString("hotel_booking_date", etCheckIn.getText().toString());
        ed.putString("hotel_booking_detail", detail);
        ed.putString("hotel_booking_total", tvTotalHarga.getText().toString());
        
        // Simpan Data Notifikasi
        ed.putBoolean("hotel_booked", true);
        ed.putString("notif_hotel_title", "Pesanan Hotel Berhasil!");
        ed.putString("notif_hotel_desc", "Kamar di " + spinnerHotel.getSelectedItem().toString() + " siap untuk tanggal " + etCheckIn.getText().toString());
        
        ed.apply();
    }
}