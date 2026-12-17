package com.example.sakaydabaw;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class ReportDriverActivity extends AppCompatActivity {

    private final MaterialButton[] chips = new MaterialButton[6];
    private final boolean[] chipSelected = {false, true, false, false, false, false}; // "Fare concern" selected by default matching design

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_driver);

        ImageView btnBack = findViewById(R.id.btnBack);
        MaterialButton btnSubmitReport = findViewById(R.id.btnSubmitReport);
        MaterialButton btnCancelReport = findViewById(R.id.btnCancelReport);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        chips[0] = findViewById(R.id.chipUnsafe);
        chips[1] = findViewById(R.id.chipFare);
        chips[2] = findViewById(R.id.chipRude);
        chips[3] = findViewById(R.id.chipHelmet);
        chips[4] = findViewById(R.id.chipWrongDrop);
        chips[5] = findViewById(R.id.chipOther);

        // Setup Chip Toggle Listeners
        for (int i = 0; i < chips.length; i++) {
            final int index = i;
            if (chips[i] != null) {
                updateChipVisual(i);
                chips[i].setOnClickListener(v -> {
                    chipSelected[index] = !chipSelected[index];
                    updateChipVisual(index);
                });
            }
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnCancelReport != null) {
            btnCancelReport.setOnClickListener(v -> finish());
        }

        if (btnSubmitReport != null) {
            btnSubmitReport.setOnClickListener(v -> {
                Toast.makeText(this, "Report submitted successfully. We will review it shortly.", Toast.LENGTH_LONG).show();
                finish();
            });
        }

        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_activity);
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

    private void updateChipVisual(int index) {
        if (chips[index] == null) return;
        if (chipSelected[index]) {
            chips[index].setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E8F5E9")));
            chips[index].setTextColor(Color.parseColor("#2E7D32"));
            chips[index].setStrokeColor(ColorStateList.valueOf(Color.parseColor("#C8E6C9")));
        } else {
            chips[index].setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
            chips[index].setTextColor(Color.parseColor("#5B6472"));
            chips[index].setStrokeColor(ColorStateList.valueOf(Color.parseColor("#DDE3EA")));
        }
    }
}
