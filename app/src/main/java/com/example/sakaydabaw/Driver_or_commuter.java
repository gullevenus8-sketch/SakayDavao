package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

public class Driver_or_commuter extends AppCompatActivity {

    public static final String PREFS_NAME = "user_prefs";
    public static final String KEY_USER_ROLE = "user_role";
    public static final String ROLE_DRIVER = "driver";
    public static final String ROLE_COMMUTER = "commuter";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.driver_or_commuter);

        Button btnDriver = findViewById(R.id.btnDriver);
        Button btnCommuter = findViewById(R.id.btnCommuter);

        // Driver -> Driver Dashboard
        if (btnDriver != null) {
            btnDriver.setOnClickListener(v -> {
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                        .edit()
                        .putString(KEY_USER_ROLE, ROLE_DRIVER)
                        .apply();
                saveRoleToFirebase(ROLE_DRIVER);
                Intent intent = new Intent(Driver_or_commuter.this, DriverHomeActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Commuter -> Commuter Dashboard
        if (btnCommuter != null) {
            btnCommuter.setOnClickListener(v -> {
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                        .edit()
                        .putString(KEY_USER_ROLE, ROLE_COMMUTER)
                        .apply();
                saveRoleToFirebase(ROLE_COMMUTER);
                Intent intent = new Intent(Driver_or_commuter.this, DashboardActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void saveRoleToFirebase(String role) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String uid = user.getUid();
            String targetNode = role.equals(ROLE_DRIVER) ? "Drivers" : "Commuters";
            FirebaseDatabase.getInstance().getReference("Users").child(uid).get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    Object data = snapshot.getValue();
                    FirebaseDatabase.getInstance().getReference(targetNode).child(uid).setValue(data);
                    FirebaseDatabase.getInstance().getReference(targetNode).child(uid).child("role").setValue(role);
                    FirebaseDatabase.getInstance().getReference("Users").child(uid).removeValue();
                } else {
                    FirebaseDatabase.getInstance().getReference(targetNode).child(uid).child("role").setValue(role);
                }
            });
        }
    }
}
