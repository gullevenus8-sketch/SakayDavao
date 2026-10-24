package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DriverTripsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_trips);

        // Bottom Navigation Setup
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_driver_trips);

            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();

                if (id == R.id.nav_driver_home) {
                    return true;
                } else if (id == R.id.nav_driver_trips) {
                    startActivity(new Intent(this, DriverTripsActivity.class));
                    return true;
                } else if (id == R.id.nav_driver_wallet) {
                    Toast.makeText(this, "Driver Wallet coming soon!", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == R.id.nav_driver_account) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    return true;
                }
                return false;
            });
        }
    }
}