package com.example.sakaydabaw;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class RateRideActivity extends AppCompatActivity {

    private final TextView[] stars = new TextView[5];
    private TextView tvRatingLabel;
    private int currentRating = 4;

    private final MaterialButton[] chips = new MaterialButton[4];
    private final boolean[] chipSelected = {true, true, false, false};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rate_ride);

        ImageView btnBack = findViewById(R.id.btnBack);
        MaterialButton btnSubmitReview = findViewById(R.id.btnSubmitReview);
        MaterialButton btnNotNow = findViewById(R.id.btnNotNow);
        MaterialButton btnReportConcern = findViewById(R.id.btnReportConcern);
        EditText etReview = findViewById(R.id.etReview);
        tvRatingLabel = findViewById(R.id.tvRatingLabel);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        stars[0] = findViewById(R.id.star1);
        stars[1] = findViewById(R.id.star2);
        stars[2] = findViewById(R.id.star3);
        stars[3] = findViewById(R.id.star4);
        stars[4] = findViewById(R.id.star5);

        chips[0] = findViewById(R.id.chipSafe);
        chips[1] = findViewById(R.id.chipPolite);
        chips[2] = findViewById(R.id.chipHelmet);
        chips[3] = findViewById(R.id.chipOnTime);

        // Setup Star Click Listeners (1 to 5 stars)
        for (int i = 0; i < stars.length; i++) {
            final int starIndex = i + 1;
            if (stars[i] != null) {
                stars[i].setOnClickListener(v -> setRating(starIndex));
            }
        }

        // Setup Chip Toggle Listeners
        for (int i = 0; i < chips.length; i++) {
            final int chipIndex = i;
            if (chips[i] != null) {
                updateChipVisual(i);
                chips[i].setOnClickListener(v -> {
                    chipSelected[chipIndex] = !chipSelected[chipIndex];
                    updateChipVisual(chipIndex);
                });
            }
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnNotNow != null) {
            btnNotNow.setOnClickListener(v -> finish());
        }

        if (btnReportConcern != null) {
            btnReportConcern.setOnClickListener(v -> {
                Intent intent = new Intent(RateRideActivity.this, ReportDriverActivity.class);
                startActivity(intent);
            });
        }

        if (btnSubmitReview != null) {
            btnSubmitReview.setOnClickListener(v -> {
                Toast.makeText(this, "Submitted " + currentRating + " stars rating! Thank you.", Toast.LENGTH_LONG).show();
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

    private void setRating(int rating) {
        currentRating = rating;
        for (int i = 0; i < stars.length; i++) {
            if (stars[i] != null) {
                if (i < rating) {
                    stars[i].setText("★");
                    stars[i].setTextColor(Color.parseColor("#34A853"));
                } else {
                    stars[i].setText("☆");
                    stars[i].setTextColor(Color.parseColor("#9CA3AF"));
                }
            }
        }

        String label;
        switch (rating) {
            case 1: label = "1 star • Poor ride"; break;
            case 2: label = "2 stars • Fair ride"; break;
            case 3: label = "3 stars • Average ride"; break;
            case 4: label = "4 out of 5 • Good ride"; break;
            case 5: label = "5 stars • Excellent ride!"; break;
            default: label = rating + " stars"; break;
        }
        if (tvRatingLabel != null) {
            tvRatingLabel.setText(label);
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
