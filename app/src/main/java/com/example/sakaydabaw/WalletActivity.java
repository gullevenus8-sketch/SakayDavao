package com.example.sakaydabaw;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class WalletActivity extends AppCompatActivity {

    private TextView tvWalletSubtitle;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Commuters");

        tvWalletSubtitle = findViewById(R.id.tvWalletSubtitle);

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String cachedName = prefs.getString("user_name", null);
        if (cachedName != null && !cachedName.isEmpty() && tvWalletSubtitle != null) {
            tvWalletSubtitle.setText(cachedName + " • Sakay Davao");
        }

        loadUserData();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_wallet);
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

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        usersRef.child(user.getUid()).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                String name = snapshot.child("fullName").getValue(String.class);
                if (name != null && !name.isEmpty() && tvWalletSubtitle != null) {
                    tvWalletSubtitle.setText(name + " • Sakay Davao");
                }
            } else {
                FirebaseDatabase.getInstance().getReference("Users").child(user.getUid()).get()
                        .addOnSuccessListener(userSnapshot -> {
                            if (userSnapshot.exists()) {
                                String name = userSnapshot.child("fullName").getValue(String.class);
                                if (name != null && !name.isEmpty() && tvWalletSubtitle != null) {
                                    tvWalletSubtitle.setText(name + " • Sakay Davao");
                                }
                            }
                        });
            }
        });
    }
}
