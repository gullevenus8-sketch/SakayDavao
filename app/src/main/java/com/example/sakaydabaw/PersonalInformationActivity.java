package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class PersonalInformationActivity extends AppCompatActivity {

    private EditText etFullName, etPhone, etEmail;
    private LinearLayout layoutEmergencyDisplay;
    private TextView tvEmergencyName, tvEmergencyPhone;
    private MaterialButton btnAddEmergency;

    private FirebaseAuth mAuth;
    private DatabaseReference usersRef;

    private String emergencyName = "";
    private String emergencyPhone = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_information);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Commuters");

        ImageView btnBack = findViewById(R.id.btnBack);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        btnAddEmergency = findViewById(R.id.btnAddEmergency);
        MaterialButton btnSave = findViewById(R.id.btnSave);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        layoutEmergencyDisplay = findViewById(R.id.layoutEmergencyDisplay);
        tvEmergencyName = findViewById(R.id.tvEmergencyName);
        tvEmergencyPhone = findViewById(R.id.tvEmergencyPhone);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        loadUserData();

        if (btnAddEmergency != null) {
            btnAddEmergency.setOnClickListener(v -> showAddEmergencyDialog());
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> saveUserData());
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

    private void showAddEmergencyDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Emergency Contact");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText inputName = new EditText(this);
        inputName.setHint("Contact Name");
        inputName.setText(emergencyName);
        layout.addView(inputName);

        final EditText inputPhone = new EditText(this);
        inputPhone.setHint("Contact Phone Number");
        inputPhone.setText(emergencyPhone);
        layout.addView(inputPhone);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            emergencyName = inputName.getText().toString().trim();
            emergencyPhone = inputPhone.getText().toString().trim();
            updateEmergencyUI();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void updateEmergencyUI() {
        if (!emergencyName.isEmpty() || !emergencyPhone.isEmpty()) {
            if (layoutEmergencyDisplay != null) layoutEmergencyDisplay.setVisibility(View.VISIBLE);
            if (tvEmergencyName != null) tvEmergencyName.setText(emergencyName);
            if (tvEmergencyPhone != null) tvEmergencyPhone.setText(emergencyPhone);
            if (btnAddEmergency != null) btnAddEmergency.setText("Edit emergency contact");
        } else {
            if (layoutEmergencyDisplay != null) layoutEmergencyDisplay.setVisibility(View.GONE);
            if (btnAddEmergency != null) btnAddEmergency.setText("Add emergency contact");
        }
    }

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            if (etFullName != null) etFullName.setText("Venus M. Gulle");
            if (etPhone != null) etPhone.setText("+63 917 123 4567");
            return;
        }

        usersRef.child(user.getUid()).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                String name = snapshot.child("fullName").getValue(String.class);
                String phone = snapshot.child("phone").getValue(String.class);
                String email = snapshot.child("email").getValue(String.class);
                emergencyName = snapshot.child("emergencyName").getValue(String.class);
                emergencyPhone = snapshot.child("emergencyPhone").getValue(String.class);

                if (name != null && etFullName != null) etFullName.setText(name);
                if (phone != null && etPhone != null) etPhone.setText(phone);
                if (email != null && etEmail != null) etEmail.setText(email);
                if (emergencyName == null) emergencyName = "";
                if (emergencyPhone == null) emergencyPhone = "";
                updateEmergencyUI();
            } else {
                if (etFullName != null) etFullName.setText("Venus M. Gulle");
                if (etPhone != null) etPhone.setText("+63 917 123 4567");
                if (user.getEmail() != null && etEmail != null) etEmail.setText(user.getEmail());
                updateEmergencyUI();
            }
        }).addOnFailureListener(e -> {
            if (etFullName != null) etFullName.setText("Venus M. Gulle");
            if (etPhone != null) etPhone.setText("+63 917 123 4567");
            updateEmergencyUI();
        });
    }

    private void saveUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Not signed in", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etFullName != null ? etFullName.getText().toString().trim() : "";
        String phone = etPhone != null ? etPhone.getText().toString().trim() : "";
        String email = etEmail != null ? etEmail.getText().toString().trim() : "";

        String uid = user.getUid();
        usersRef.child(uid).child("fullName").setValue(name);
        usersRef.child(uid).child("phone").setValue(phone);
        usersRef.child(uid).child("email").setValue(email);
        usersRef.child(uid).child("emergencyName").setValue(emergencyName);
        usersRef.child(uid).child("emergencyPhone").setValue(emergencyPhone);

        Toast.makeText(this, "Profile and emergency contact updated successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
