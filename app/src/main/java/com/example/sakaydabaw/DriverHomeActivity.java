package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DriverHomeActivity extends AppCompatActivity {

    private static final String SHARED_RIDE_ID = "demo_ride_01";

    private DatabaseReference activeRideRef;
    private ValueEventListener bookingListener;

    private CardView layoutBookingPrompt;
    private TextView tvBookingInfo;
    private TextView tvDriverGreeting, tvDriverSubtitle;

    private Double latestCustomerLat = null;
    private Double latestCustomerLng = null;
    private Double latestDropoffLat = null;
    private Double latestDropoffLng = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_home);

        activeRideRef = FirebaseDatabase.getInstance()
                .getReference("ActiveRides")
                .child(SHARED_RIDE_ID);

        layoutBookingPrompt = findViewById(R.id.layoutBookingPrompt);
        tvBookingInfo = findViewById(R.id.tvBookingInfo);
        tvDriverGreeting = findViewById(R.id.tvDriverGreeting);
        tvDriverSubtitle = findViewById(R.id.tvDriverSubtitle);

        loadDriverFullName();

        if (layoutBookingPrompt != null) {
            layoutBookingPrompt.setVisibility(View.GONE);
        }

        // Buttons
        Button btnAccept = findViewById(R.id.btnAccept);
        Button btnDecline = findViewById(R.id.btnDecline);

        // Accept Ride Button Click Listener -> Updates Firebase status & launches DriverMapView
        if (btnAccept != null) {
            btnAccept.setOnClickListener(v -> {
                Map<String, Object> acceptUpdates = new HashMap<>();
                acceptUpdates.put("status", "accepted");
                acceptUpdates.put("acceptedAt", System.currentTimeMillis());
                activeRideRef.updateChildren(acceptUpdates);

                if (layoutBookingPrompt != null) {
                    layoutBookingPrompt.setVisibility(View.GONE);
                }

                // Fallback Davao coordinates (Abreeza Mall to Davao Doctors Hospital)
                double pickupLat = latestCustomerLat != null ? latestCustomerLat : 7.0855;
                double pickupLng = latestCustomerLng != null ? latestCustomerLng : 125.6133;
                double dropoffLat = latestDropoffLat != null ? latestDropoffLat : 7.0736;
                double dropoffLng = latestDropoffLng != null ? latestDropoffLng : 125.6111;

                Intent intent = new Intent(DriverHomeActivity.this, DriverMapView.class);
                intent.putExtra("RIDE_ID", SHARED_RIDE_ID);
                intent.putExtra("EXTRA_PICKUP_LAT", pickupLat);
                intent.putExtra("EXTRA_PICKUP_LNG", pickupLng);
                intent.putExtra("EXTRA_DROPOFF_LAT", dropoffLat);
                intent.putExtra("EXTRA_DROPOFF_LNG", dropoffLng);
                startActivity(intent);
            });
        }

        if (btnDecline != null) {
            btnDecline.setOnClickListener(v -> {
                Map<String, Object> declineUpdates = new HashMap<>();
                declineUpdates.put("status", "declined");
                declineUpdates.put("declinedAt", System.currentTimeMillis());
                activeRideRef.updateChildren(declineUpdates);

                if (layoutBookingPrompt != null) {
                    layoutBookingPrompt.setVisibility(View.GONE);
                }
                Toast.makeText(this, "Ride Declined", Toast.LENGTH_SHORT).show();
            });
        }

        // Map Preview Click Listener -> Navigates to DriverMapView with Shared RIDE_ID
        CardView cardMapPreview = findViewById(R.id.cardMapPreview);
        if (cardMapPreview != null) {
            cardMapPreview.setOnClickListener(v -> {
                Intent intent = new Intent(DriverHomeActivity.this, DriverMapView.class);
                intent.putExtra("RIDE_ID", SHARED_RIDE_ID);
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

        observeBookingRequests();
    }

    private void loadDriverFullName() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            return;
        }

        String uid = currentUser.getUid();
        FirebaseDatabase.getInstance().getReference("Drivers").child(uid).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String fullName = snapshot.child("fullName").getValue(String.class);
                        if (fullName != null && !fullName.isEmpty()) {
                            if (tvDriverGreeting != null) tvDriverGreeting.setText("Mabuhay, " + fullName + "!");
                            if (tvDriverSubtitle != null) tvDriverSubtitle.setText(fullName + " • Driver partner");
                            return;
                        }
                    }
                    FirebaseDatabase.getInstance().getReference("Users").child(uid).get()
                            .addOnSuccessListener(userSnapshot -> {
                                if (userSnapshot.exists()) {
                                    String fullName = userSnapshot.child("fullName").getValue(String.class);
                                    if (fullName != null && !fullName.isEmpty()) {
                                        if (tvDriverGreeting != null) tvDriverGreeting.setText("Mabuhay, " + fullName + "!");
                                        if (tvDriverSubtitle != null) tvDriverSubtitle.setText(fullName + " • Driver partner");
                                        return;
                                    }
                                }
                                String cachedName = getSharedPreferences("user_prefs", MODE_PRIVATE).getString("user_name", null);
                                if (cachedName != null && !cachedName.isEmpty()) {
                                    if (tvDriverGreeting != null) tvDriverGreeting.setText("Mabuhay, " + cachedName + "!");
                                    if (tvDriverSubtitle != null) tvDriverSubtitle.setText(cachedName + " • Driver partner");
                                } else if (currentUser.getEmail() != null) {
                                    String email = currentUser.getEmail();
                                    String nameFromEmail = email.substring(0, email.indexOf('@'));
                                    if (tvDriverGreeting != null) tvDriverGreeting.setText("Mabuhay, " + nameFromEmail + "!");
                                    if (tvDriverSubtitle != null) tvDriverSubtitle.setText(nameFromEmail + " • Driver partner");
                                }
                            });
                });
    }

    private void observeBookingRequests() {
        if (activeRideRef == null || bookingListener != null) return;

        bookingListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    if (layoutBookingPrompt != null) {
                        layoutBookingPrompt.setVisibility(View.GONE);
                    }
                    return;
                }

                String status = snapshot.child("status").getValue(String.class);
                latestCustomerLat = snapshot.child("customerLat").getValue(Double.class);
                latestCustomerLng = snapshot.child("customerLng").getValue(Double.class);
                latestDropoffLat = snapshot.child("dropoffLat").getValue(Double.class);
                latestDropoffLng = snapshot.child("dropoffLng").getValue(Double.class);

                if ("booked".equalsIgnoreCase(status)) {
                    if (layoutBookingPrompt != null) {
                        layoutBookingPrompt.setVisibility(View.VISIBLE);
                    }
                    if (tvBookingInfo != null) {
                        if (latestCustomerLat != null && latestCustomerLng != null) {
                            tvBookingInfo.setText(String.format(Locale.US,
                                    "📍 Pickup: %.5f, %.5f",
                                    latestCustomerLat, latestCustomerLng));
                        } else {
                            tvBookingInfo.setText("📍 New commuter booking (" + SHARED_RIDE_ID + ")");
                        }
                    }
                } else {
                    if (layoutBookingPrompt != null) {
                        layoutBookingPrompt.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        };

        activeRideRef.addValueEventListener(bookingListener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (activeRideRef != null && bookingListener != null) {
            activeRideRef.removeEventListener(bookingListener);
        }
    }
}
