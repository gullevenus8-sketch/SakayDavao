package com.example.sakaydabaw;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvContact;
    private MaterialButton btnSignOut;
    private MaterialCardView rowPersonal, rowSafety, rowWallet, rowReliability, rowPenalties;
    private BottomNavigationView bottomNav;

    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile);

        // Initialize Firebase Auth & Commuters Database
        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Commuters");

        // Bind Views
        tvName = findViewById(R.id.tvName);
        tvContact = findViewById(R.id.tvContact);
        btnSignOut = findViewById(R.id.btnSignOut);

        rowPersonal = findViewById(R.id.rowPersonal);
        rowSafety = findViewById(R.id.rowSafety);
        rowWallet = findViewById(R.id.rowWallet);
        rowReliability = findViewById(R.id.rowReliability);
        rowPenalties = findViewById(R.id.rowPenalties);
        bottomNav = findViewById(R.id.bottomNav);

        // Load profile data for the currently signed-in Firebase commuter
        loadUserData();

        // Option Rows Click Listeners
        if (rowPersonal != null) {
            rowPersonal.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, PersonalInformationActivity.class);
                startActivity(intent);
            });
        }

        if (rowSafety != null) {
            rowSafety.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, SafetyVerificationActivity.class);
                startActivity(intent);
            });
        }

        if (rowWallet != null) {
            rowWallet.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, WalletActivity.class);
                startActivity(intent);
            });
        }

        if (rowReliability != null) {
            rowReliability.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, ReliabilityScoreActivity.class);
                startActivity(intent);
            });
        }

        if (rowPenalties != null) {
            rowPenalties.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, RestoreAccessActivity.class);
                startActivity(intent);
            });
        }

        // Sign Out Button Listener
        if (btnSignOut != null) {
            btnSignOut.setOnClickListener(v -> {
                mAuth.signOut();
                Intent loginIntent = new Intent(ProfileActivity.this, LoginActivity.class);
                loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(loginIntent);
                finish();
            });
        }

        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    Intent intent = new Intent(ProfileActivity.this, DashboardActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (id == R.id.nav_activity) {
                    Intent intent = new Intent(ProfileActivity.this, RideHistoryActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (id == R.id.nav_wallet) {
                    Intent intent = new Intent(ProfileActivity.this, WalletActivity.class);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (id == R.id.nav_profile) {
                    return true;
                }
                return false;
            });
            bottomNav.setSelectedItemId(R.id.nav_profile);
        }
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String cachedName = prefs.getString("user_name", null);
        String cachedPhone = prefs.getString("user_phone", null);

        if (cachedName != null && !cachedName.isEmpty() && tvName != null) {
            tvName.setText(cachedName);
        }
        if (cachedPhone != null && !cachedPhone.isEmpty() && tvContact != null) {
            tvContact.setText(cachedPhone);
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        String uid = currentUser.getUid();
        usersRef.child(uid).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String name = snapshot.child("fullName").getValue(String.class);
                        String phone = snapshot.child("phone").getValue(String.class);
                        String email = snapshot.child("email").getValue(String.class);

                        if (name != null && !name.isEmpty() && tvName != null) {
                            tvName.setText(name);
                            prefs.edit().putString("user_name", name).apply();
                        }

                        if (phone != null && !phone.isEmpty() && tvContact != null) {
                            tvContact.setText(phone);
                            prefs.edit().putString("user_phone", phone).apply();
                        } else if (email != null && !email.isEmpty() && tvContact != null) {
                            tvContact.setText(email);
                        } else if (currentUser.getEmail() != null && tvContact != null) {
                            tvContact.setText(currentUser.getEmail());
                        }
                    } else {
                        // Fallback to Users node
                        FirebaseDatabase.getInstance().getReference("Users").child(uid).get()
                                .addOnSuccessListener(userSnapshot -> {
                                    if (userSnapshot.exists()) {
                                        String name = userSnapshot.child("fullName").getValue(String.class);
                                        String phone = userSnapshot.child("phone").getValue(String.class);
                                        String email = userSnapshot.child("email").getValue(String.class);

                                        if (name != null && !name.isEmpty() && tvName != null) {
                                            tvName.setText(name);
                                            prefs.edit().putString("user_name", name).apply();
                                        }
                                        if (phone != null && !phone.isEmpty() && tvContact != null) {
                                            tvContact.setText(phone);
                                            prefs.edit().putString("user_phone", phone).apply();
                                        } else if (email != null && !email.isEmpty() && tvContact != null) {
                                            tvContact.setText(email);
                                        }
                                    }
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    // Keep cached fallback
                });
    }
}
