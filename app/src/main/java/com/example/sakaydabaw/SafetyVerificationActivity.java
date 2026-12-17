package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class SafetyVerificationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_safety_verification);

        ImageView btnBack = findViewById(R.id.btnBack);
        MaterialCardView rowEmergency = findViewById(R.id.rowEmergency);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (rowEmergency != null) {
            rowEmergency.setOnClickListener(v -> {
                Intent intent = new Intent(SafetyVerificationActivity.this, PersonalInformationActivity.class);
                startActivity(intent);
            });
        }

        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_profile);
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
