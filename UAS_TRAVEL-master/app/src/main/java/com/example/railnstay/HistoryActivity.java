package com.example.railnstay;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        
        // Cek data Riwayat Kereta
        boolean hasTrain = sharedPref.getBoolean("has_train_booking", false);
        CardView cardTrain = findViewById(R.id.cardHistoryTrain);
        if (hasTrain && cardTrain != null) {
            cardTrain.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tvTrainDate)).setText(sharedPref.getString("train_booking_date", "-"));
            ((TextView) findViewById(R.id.tvTrainDetail)).setText(sharedPref.getString("train_booking_detail", ""));
            ((TextView) findViewById(R.id.tvTrainTotal)).setText(sharedPref.getString("train_booking_total", "Rp 0"));
            
            findViewById(R.id.btnRescheduleTrain).setOnClickListener(v -> {
                Toast.makeText(this, "Silakan pilih jadwal kereta baru", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, BookingActivity.class));
            });
        }

        // Cek data Riwayat Hotel
        boolean hasHotel = sharedPref.getBoolean("has_hotel_booking", false);
        CardView cardHotel = findViewById(R.id.cardHistoryHotel);
        if (hasHotel && cardHotel != null) {
            cardHotel.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tvHotelDate)).setText(sharedPref.getString("hotel_booking_date", "-"));
            ((TextView) findViewById(R.id.tvHotelDetail)).setText(sharedPref.getString("hotel_booking_detail", ""));
            ((TextView) findViewById(R.id.tvHotelTotal)).setText(sharedPref.getString("hotel_booking_total", "Rp 0"));
            
            findViewById(R.id.btnRescheduleHotel).setOnClickListener(v -> {
                Toast.makeText(this, "Silakan pilih tanggal hotel baru", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, HotelBookingActivity.class));
            });
        }

        // Jika tidak ada data sama sekali
        if (!hasTrain && !hasHotel) {
            findViewById(R.id.tvEmptyHistory).setVisibility(View.VISIBLE);
        }

        // Navigasi Bawah
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_history);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_notifications) {
                startActivity(new Intent(this, NotificationsActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_history) {
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }
}