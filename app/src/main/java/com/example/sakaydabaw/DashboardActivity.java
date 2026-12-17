package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    TextView tvUserName; // Greeting TextView on your dashboard

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // 0. Load logged-in user's Full Name from Firebase Realtime Database
        tvUserName = findViewById(R.id.Greeting_input);
        loadUserFullName();

        // 1. Search Bar Click Listener
        View searchBar = findViewById(R.id.Search_input);
        if (searchBar != null) {
            searchBar.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, MapActivity.class);
                startActivity(intent);
            });
        }

        // Notifications Button
        ImageButton btnNotif = findViewById(R.id.btnNotif);
        if (btnNotif != null) {
            btnNotif.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, NotificationsActivity.class);
                startActivity(intent);
            });
        }

        // 2. Book Ride Card Action
        View btnBookRide = findViewById(R.id.cardBookRide);
        if (btnBookRide != null) {
            btnBookRide.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, MapActivity.class);
                startActivity(intent);
            });
        }

        // 3. Saved Places Card Action
        View cardSavedPlaces = findViewById(R.id.cardSavedPlaces);
        if (cardSavedPlaces != null) {
            cardSavedPlaces.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, SavedPlacesActivity.class);
                startActivity(intent);
            });
        }

        // 4. Promo Card Action
        View cardPromo = findViewById(R.id.cardPromo);
        if (cardPromo != null) {
            cardPromo.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, PromosActivity.class);
                startActivity(intent);
            });
        }

        // 5. Ride History Card Action
        View btnRideHistory = findViewById(R.id.cardRideHistory);
        if (btnRideHistory != null) {
            btnRideHistory.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, RideHistoryActivity.class);
                startActivity(intent);
            });
        }

        // 6. Drivers RecyclerView Setup
        RecyclerView rvDrivers = findViewById(R.id.rvDrivers);
        if (rvDrivers != null) {
            List<Driver> drivers = new ArrayList<>();
            drivers.add(new Driver("Kuya Pace", "Yamaha Mio (Green)", 4.9f, "50m away"));
            drivers.add(new Driver("Kuya Birao", "Honda (Black)", 4.8f, "50m away"));

            rvDrivers.setLayoutManager(new LinearLayoutManager(this));
            rvDrivers.setAdapter(new DriverAdapter(drivers, driver -> {
                Intent intent = new Intent(DashboardActivity.this, ConfirmBookingActivity.class);
                startActivity(intent);
            }));
        }

        // 7. Bottom Navigation Bar Setup
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_home);

            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    return true;
                } else if (id == R.id.nav_activity) {
                    Intent intent = new Intent(DashboardActivity.this, RideHistoryActivity.class);
                    startActivity(intent);
                    return true;
                } else if (id == R.id.nav_wallet) {
                    Intent intent = new Intent(DashboardActivity.this, WalletActivity.class);
                    startActivity(intent);
                    return true;
                } else if (id == R.id.nav_profile) {
                    Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
                    startActivity(intent);
                    return true;
                }
                return false;
            });
        }
    }

    private void loadUserFullName() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null || tvUserName == null) {
            return;
        }

        String uid = currentUser.getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(uid);

        userRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                String fullName = snapshot.child("fullName").getValue(String.class);
                if (fullName != null && !fullName.isEmpty()) {
                    tvUserName.setText("Mabuhay, " + fullName + "!");
                }
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Failed to load user name", Toast.LENGTH_SHORT).show()
        );
    }
}
