package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DriverWallet extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_wallet);

        Button btnCashOut = findViewById(R.id.btnCashOutGCash);
        if (btnCashOut != null) {
            btnCashOut.setOnClickListener(v ->
                    Toast.makeText(this, "Initiating GCash Cash Out...", Toast.LENGTH_SHORT).show());
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_driver_wallet);

            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_driver_home) {
                    startActivity(new Intent(this, DriverHomeActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_driver_trips) {
                    startActivity(new Intent(this, DriverTripsActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_driver_wallet) {
                    return true;
                } else if (id == R.id.nav_driver_account) {
                    startActivity(new Intent(this, ProfileActivity.class));
                    finish();
                    return true;
                }
                return false;
            });
        }
    }
}