package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RestoreAccessActivity extends AppCompatActivity {

    private TextView tvUserSubtitle;
    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restore_access);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Commuters");

        ImageView btnBack = findViewById(R.id.btnBack);
        tvUserSubtitle = findViewById(R.id.tvUserSubtitle);
        MaterialButton btnAppeal = findViewById(R.id.btnAppeal);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        loadUserData();

        if (btnAppeal != null) {
            btnAppeal.setOnClickListener(v ->
                    Toast.makeText(this, "Appeal submitted to support.", Toast.LENGTH_SHORT).show()
            );
        }

        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_profile);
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

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            if (tvUserSubtitle != null) tvUserSubtitle.setText("Venus M. Gulle • Later example: 14 Oct");
            return;
        }

        usersRef.child(user.getUid()).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                String name = snapshot.child("fullName").getValue(String.class);
                if (name != null && !name.isEmpty() && tvUserSubtitle != null) {
                    tvUserSubtitle.setText(name + " • Later example: 14 Oct");
                }
            } else {
                if (tvUserSubtitle != null) tvUserSubtitle.setText("Venus M. Gulle • Later example: 14 Oct");
            }
        }).addOnFailureListener(e -> {
            if (tvUserSubtitle != null) tvUserSubtitle.setText("Venus M. Gulle • Later example: 14 Oct");
        });
    }
}
