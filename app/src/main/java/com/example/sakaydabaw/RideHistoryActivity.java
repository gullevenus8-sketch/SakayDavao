package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class RideHistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ride_history);

        Button btnRideAgain1 = findViewById(R.id.btnRideAgain1);
        Button btnRideAgain2 = findViewById(R.id.btnRideAgain2);
        Button btnRate1 = findViewById(R.id.btnRate1);
        Button btnRate2 = findViewById(R.id.btnRate2);

        if (btnRideAgain1 != null) {
            btnRideAgain1.setOnClickListener(v -> {
                Intent intent = new Intent(RideHistoryActivity.this, ConfirmBookingActivity.class);
                startActivity(intent);
            });
        }

        if (btnRideAgain2 != null) {
            btnRideAgain2.setOnClickListener(v -> {
                Intent intent = new Intent(RideHistoryActivity.this, ConfirmBookingActivity.class);
                startActivity(intent);
            });
        }

        if (btnRate1 != null) {
            btnRate1.setOnClickListener(v -> {
                Intent intent = new Intent(RideHistoryActivity.this, RateRideActivity.class);
                startActivity(intent);
            });
        }

        if (btnRate2 != null) {
            btnRate2.setOnClickListener(v -> {
                Intent intent = new Intent(RideHistoryActivity.this, RateRideActivity.class);
                startActivity(intent);
            });
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_activity);

            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(this, DashboardActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_activity) {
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
