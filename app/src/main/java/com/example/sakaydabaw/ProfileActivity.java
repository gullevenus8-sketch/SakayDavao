package com.example.sakaydabaw;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvContact;
    private ImageButton ivEdit;
    private MaterialButton btnSignOut;
    private MaterialCardView rowPersonal, rowSafety, rowWallet, rowSettings;
    private BottomNavigationView bottomNav;
    private SakayDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile);

        // Initialize Database Helper
        dbHelper = new SakayDatabaseHelper(this);

        // Bind Views
        tvName = findViewById(R.id.tvName);
        tvContact = findViewById(R.id.tvContact);
        ivEdit = findViewById(R.id.ivEdit);
        btnSignOut = findViewById(R.id.btnSignOut);

        rowPersonal = findViewById(R.id.rowPersonal);
        rowSafety = findViewById(R.id.rowSafety);
        rowWallet = findViewById(R.id.rowWallet);
        rowSettings = findViewById(R.id.rowSettings);
        bottomNav = findViewById(R.id.bottomNav);

        // Retrieve user data passed from Login Activity
        String userPhoneOrEmail = getIntent().getStringExtra("USER_PHONE");
        if (userPhoneOrEmail != null && !userPhoneOrEmail.isEmpty()) {
            loadUserData(userPhoneOrEmail);
        }

        // Edit Profile Click Listener
        ivEdit.setOnClickListener(v ->
                Toast.makeText(this, "Edit Profile Clicked", Toast.LENGTH_SHORT).show()
        );

        // Option Rows Click Listeners
        rowPersonal.setOnClickListener(v ->
                Toast.makeText(this, "Personal Information Clicked", Toast.LENGTH_SHORT).show()
        );

        rowSafety.setOnClickListener(v ->
                Toast.makeText(this, "Safety & Verification Clicked", Toast.LENGTH_SHORT).show()
        );

        rowWallet.setOnClickListener(v ->
                Toast.makeText(this, "Wallet & Payments Clicked", Toast.LENGTH_SHORT).show()
        );

        rowSettings.setOnClickListener(v ->
                Toast.makeText(this, "App Settings Clicked", Toast.LENGTH_SHORT).show()
        );

        // Sign Out Button Listener
        btnSignOut.setOnClickListener(v -> {
            Intent loginIntent = new Intent(ProfileActivity.this, LoginActivity.class);
            loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(loginIntent);
            finish();
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            // Force the bottom bar to highlight the Profile tab
            bottomNav.setSelectedItemId(R.id.nav_profile);

            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    Intent intent = new Intent(ProfileActivity.this, DashboardActivity.class);
                    startActivity(intent);
                    finish(); // Close ProfileActivity so back stack stays clean
                    return true;
                } else if (id == R.id.nav_profile) {
                    return true; // Already on Profile
                }
                return false;
            });
        }
    }

    private void loadUserData(String identifier) {
        Cursor cursor = dbHelper.getUserDetails(identifier);
        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(SakayDatabaseHelper.COLUMN_NAME));
            String phone = cursor.getString(cursor.getColumnIndexOrThrow(SakayDatabaseHelper.COLUMN_PHONE));

            tvName.setText(name);
            tvContact.setText(phone);
            cursor.close();
        }
    }
}