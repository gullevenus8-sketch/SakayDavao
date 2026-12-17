package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class DriverOnTheWayActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_on_the_way);

        MaterialButton btnCall = findViewById(R.id.btnCall);
        MaterialButton btnMessage = findViewById(R.id.btnMessage);
        MaterialCardView rowSafetyHelp = findViewById(R.id.rowSafetyHelp);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        if (btnCall != null) {
            btnCall.setOnClickListener(v -> {
                Intent intent = new Intent(DriverOnTheWayActivity.this, RideCallActivity.class);
                startActivity(intent);
            });
        }

        if (btnMessage != null) {
            btnMessage.setOnClickListener(v -> {
                Intent intent = new Intent(DriverOnTheWayActivity.this, RideMessagesActivity.class);
                startActivity(intent);
            });
        }

        if (rowSafetyHelp != null) {
            rowSafetyHelp.setOnClickListener(v ->
                    Toast.makeText(this, "Safety & Help Clicked", Toast.LENGTH_SHORT).show()
            );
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
