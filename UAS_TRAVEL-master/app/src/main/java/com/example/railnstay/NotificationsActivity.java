package com.example.railnstay;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NotificationsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        SharedPreferences pref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

        // Notifikasi Slot 1: KHUSUS KERETA
        CardView cardTrain = findViewById(R.id.cardNotif1);
        if (pref.getBoolean("train_booked", false)) {
            TextView tvTitle = findViewById(R.id.tvNotifTitle1);
            TextView tvDesc = findViewById(R.id.tvNotifDesc1);
            String title = pref.getString("notif_train_title", "Booking Kereta Berhasil!");
            String desc = pref.getString("notif_train_desc", "");
            if (tvTitle != null) tvTitle.setText(title);
            if (tvDesc != null) tvDesc.setText(desc);
            cardTrain.setOnClickListener(v -> goToDetail(title, desc));
        } else {
            cardTrain.setOnClickListener(v -> goToDetail("Tiket Kereta", "Anda belum memesan tiket kereta."));
        }

        // Notifikasi Slot 2: KHUSUS HOTEL
        CardView cardHotel = findViewById(R.id.cardNotif2);
        if (pref.getBoolean("has_hotel_booking", false)) {
            TextView tvTitle = findViewById(R.id.tvNotifTitle2);
            TextView tvDesc = findViewById(R.id.tvNotifDesc2);
            String title = pref.getString("notif_title_hotel", "Pesanan Hotel Berhasil!");
            String desc = pref.getString("notif_desc_hotel", "");
            if (tvTitle != null) tvTitle.setText(title);
            if (tvDesc != null) tvDesc.setText(desc);
            cardHotel.setOnClickListener(v -> goToDetail(title, desc));
        } else {
            cardHotel.setOnClickListener(v -> goToDetail("Booking Hotel", "Anda belum memesan hotel."));
        }

        // Notifikasi Slot 3: System (Statis)
        findViewById(R.id.cardNotif3).setOnClickListener(v -> 
            goToDetail(getString(R.string.notif_3_title), getString(R.string.notif_3_desc)));

        // Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_notifications);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_notifications) {
                return true;
            } else if (id == R.id.nav_history) {
                startActivity(new Intent(this, HistoryActivity.class));
                overridePendingTransition(0, 0);
                finish();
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

    private void goToDetail(String title, String desc) {
        Intent intent = new Intent(this, NotificationDetailActivity.class);
        intent.putExtra("title", title);
        intent.putExtra("desc", desc);
        startActivity(intent);
    }
}