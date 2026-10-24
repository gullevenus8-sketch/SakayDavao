package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DriverHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_home);

        // Buttons
        Button btnAccept = findViewById(R.id.btnAccept);
        Button btnDecline = findViewById(R.id.btnDecline);

        // Accept Ride Button Click Listener -> Launches DriverMapView with Coordinates
        if (btnAccept != null) {
            btnAccept.setOnClickListener(v -> {
                // Example Davao coordinates (Abreeza Mall to Davao Doctors Hospital)
                double pickupLat = 7.0855;
                double pickupLng = 125.6133;
                double dropoffLat = 7.0736;
                double dropoffLng = 125.6111;

                // Pass coordinates via Intent to DriverMapView
                Intent intent = new Intent(DriverHomeActivity.this, DriverMapView.class);
                intent.putExtra("EXTRA_PICKUP_LAT", pickupLat);
                intent.putExtra("EXTRA_PICKUP_LNG", pickupLng);
                intent.putExtra("EXTRA_DROPOFF_LAT", dropoffLat);
                intent.putExtra("EXTRA_DROPOFF_LNG", dropoffLng);
                startActivity(intent);
            });
        }

        if (btnDecline != null) {
            btnDecline.setOnClickListener(v ->
                    Toast.makeText(this, "Ride Declined", Toast.LENGTH_SHORT).show());
        }

        // Map Preview Click Listener -> Navigates to DriverMapView
        CardView cardMapPreview = findViewById(R.id.cardMapPreview);
        if (cardMapPreview != null) {
            cardMapPreview.setOnClickListener(v -> {
                Intent intent = new Intent(DriverHomeActivity.this, DriverMapView.class);
                startActivity(intent);
            });
        }

        // Bottom Navigation Setup
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_driver_home);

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