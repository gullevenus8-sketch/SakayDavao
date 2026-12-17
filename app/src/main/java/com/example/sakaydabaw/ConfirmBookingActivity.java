package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class ConfirmBookingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm_booking);

        ImageView btnBack = findViewById(R.id.btnBack);
        MaterialButton btnConfirmBooking = findViewById(R.id.btnConfirmBooking);
        MaterialButton btnBackBottom = findViewById(R.id.btnBackBottom);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnBackBottom != null) {
            btnBackBottom.setOnClickListener(v -> finish());
        }

        if (btnConfirmBooking != null) {
            btnConfirmBooking.setOnClickListener(v -> {
                Toast.makeText(this, "Booking confirmed! Driver is on the way.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ConfirmBookingActivity.this, com.example.sakaydabaw.DriverOnTheWayActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(this, DashboardActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_activity) {
                    startActivity(new Intent(this, RideHistoryActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_wallet) {
                    startActivity(new Intent(this, WalletActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }
    }
}
