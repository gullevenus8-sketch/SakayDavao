package com.example.sakaydabaw;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

public class LoginActivity extends AppCompatActivity {

    EditText email_input, password_input;
    TextView SignUp_redirect;
    Button btnLogIn;
    MaterialButton btnForgotPassword;
    ImageView btnGoogle, btnFacebook;

    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();

        SignUp_redirect = findViewById(R.id.SignUp_redirect);
        if (SignUp_redirect != null) {
            String signUpText = "Don't have an account? Sign Up";
            SpannableString spannableString = new SpannableString(signUpText);
            int startIndex = signUpText.indexOf("Sign Up");
            if (startIndex != -1) {
                spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.brand_green)),
                        startIndex, startIndex + "Sign Up".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannableString.setSpan(new StyleSpan(Typeface.BOLD),
                        startIndex, startIndex + "Sign Up".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            SignUp_redirect.setText(spannableString);
        }

        email_input = findViewById(R.id.email_input);
        password_input = findViewById(R.id.password_input);
        btnLogIn = findViewById(R.id.btnLogIn);
        btnForgotPassword = findViewById(R.id.btnForgotPassword);
        btnGoogle = findViewById(R.id.btnGoogle);
        btnFacebook = findViewById(R.id.btnFacebook);

        btnLogIn.setOnClickListener(v -> {
            String email = email_input.getText().toString().trim();
            String password = password_input.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            btnLogIn.setEnabled(false);

            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            Log.i("FirebaseAuth", "Login success for: " + email);
                            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                            checkRoleAfterLogin();
                        } else {
                            btnLogIn.setEnabled(true);
                            String error = task.getException() != null
                                    ? task.getException().getMessage()
                                    : "Login failed";
                            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                        }
                    });
        });

        SignUp_redirect.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
            finish();
        });

        btnForgotPassword.setOnClickListener(v -> {
            String email = email_input.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(this, "Enter your email first to reset password", Toast.LENGTH_SHORT).show();
                return;
            }
            mAuth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Password reset email sent", Toast.LENGTH_SHORT).show();
                        } else {
                            String error = task.getException() != null
                                    ? task.getException().getMessage()
                                    : "Could not send reset email";
                            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                        }
                    });
        });

        btnGoogle.setOnClickListener(v ->
                Toast.makeText(this, "Google login (demo)", Toast.LENGTH_SHORT).show()
        );

        btnFacebook.setOnClickListener(v ->
                Toast.makeText(this, "Facebook login (demo)", Toast.LENGTH_SHORT).show()
        );
    }

    private void checkRoleAfterLogin() {
        SharedPreferences prefs = getSharedPreferences(
                Driver_or_commuter.PREFS_NAME, MODE_PRIVATE);
        String cachedRole = prefs.getString(Driver_or_commuter.KEY_USER_ROLE, null);

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            openRoleScreen();
            return;
        }

        // Cache user name
        FirebaseDatabase.getInstance()
                .getReference("Users")
                .child(currentUser.getUid())
                .child("fullName")
                .get()
                .addOnSuccessListener(snapshot -> {
                    String name = snapshot.getValue(String.class);
                    if (name != null && !name.isEmpty()) {
                        prefs.edit().putString("user_name", name).apply();
                    }
                });

        FirebaseDatabase.getInstance()
                .getReference("users")
                .child(currentUser.getUid())
                .child("role")
                .get()
                .addOnSuccessListener(snapshot -> {
                    String dbRole = snapshot.getValue(String.class);
                    String activeRole = (dbRole != null && !dbRole.trim().isEmpty())
                            ? dbRole.trim().toLowerCase()
                            : cachedRole;

                    if (Driver_or_commuter.ROLE_DRIVER.equals(activeRole)) {
                        prefs.edit().putString(Driver_or_commuter.KEY_USER_ROLE, activeRole).apply();
                        openDashboard(DriverHomeActivity.class);
                    } else if (Driver_or_commuter.ROLE_COMMUTER.equals(activeRole)) {
                        prefs.edit().putString(Driver_or_commuter.KEY_USER_ROLE, activeRole).apply();
                        openDashboard(DashboardActivity.class);
                    } else {
                        openRoleScreen();
                    }
                })
                .addOnFailureListener(e -> {
                    if (Driver_or_commuter.ROLE_DRIVER.equals(cachedRole)) {
                        openDashboard(DriverHomeActivity.class);
                    } else if (Driver_or_commuter.ROLE_COMMUTER.equals(cachedRole)) {
                        openDashboard(DashboardActivity.class);
                    } else {
                        openRoleScreen();
                    }
                });
    }

    private void openDashboard(Class<?> targetActivity) {
        Intent intent = new Intent(LoginActivity.this, targetActivity);
        startActivity(intent);
        finish();
    }

    private void openRoleScreen() {
        Intent intent = new Intent(LoginActivity.this, Driver_or_commuter.class);
        startActivity(intent);
        finish();
    }
}
