package com.example.sakaydabaw;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class SignUpActivity extends AppCompatActivity {

    EditText FullName_input, Phone_input, Email_input, Password_input, ConfirmPassword_input;
    CheckBox checkbox;
    Button btnCreateAccount;
    ImageButton btnBack;
    TextView LogIn_redirect;

    FirebaseAuth mAuth;
    DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        FullName_input = findViewById(R.id.FullName_input);
        Phone_input = findViewById(R.id.Phone_input);
        Email_input = findViewById(R.id.Email_input);
        Password_input = findViewById(R.id.Password_input);
        ConfirmPassword_input = findViewById(R.id.ConfirmPassword_input);
        checkbox = findViewById(R.id.checkbox);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        btnBack = findViewById(R.id.btnBack);
        LogIn_redirect = findViewById(R.id.LogIn_redirect);

        if (LogIn_redirect != null) {
            String logText = "Already have an account? Log In";
            SpannableString spannableString = new SpannableString(logText);
            int startIndex = logText.indexOf("Log In");
            if (startIndex != -1) {
                spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.brand_green)),
                        startIndex, startIndex + "Log In".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannableString.setSpan(new StyleSpan(Typeface.BOLD),
                        startIndex, startIndex + "Log In".length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            LogIn_redirect.setText(spannableString);
        }

        btnBack.setOnClickListener(v -> finish());

        if (checkbox != null) {
            checkbox.setOnClickListener(v -> {
                if (checkbox.isChecked()) {
                    startActivity(new Intent(SignUpActivity.this, TermsActivity.class));
                }
            });
        }

        btnCreateAccount.setOnClickListener(v -> {
            String fullName = FullName_input.getText().toString().trim();
            String phone = Phone_input.getText().toString().trim();
            String email = Email_input.getText().toString().trim();
            String password = Password_input.getText().toString().trim();
            String confirmPassword = ConfirmPassword_input.getText().toString().trim();

            if (fullName.isEmpty() || phone.isEmpty() || email.isEmpty() ||
                    password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!checkbox.isChecked()) {
                Toast.makeText(this, "Please agree to the Terms & Privacy Policy", Toast.LENGTH_SHORT).show();
                return;
            }

            btnCreateAccount.setEnabled(false);

            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful() && mAuth.getCurrentUser() != null) {
                            String uid = mAuth.getCurrentUser().getUid();

                            Map<String, Object> userMap = new HashMap<>();
                            userMap.put("fullName", fullName);
                            userMap.put("phone", phone);
                            userMap.put("email", email);

                            usersRef.child(uid).setValue(userMap)
                                    .addOnSuccessListener(unused -> {
                                        getSharedPreferences("user_prefs", MODE_PRIVATE)
                                                .edit()
                                                .putString("user_name", fullName)
                                                .putString("user_phone", phone)
                                                .apply();
                                        Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(SignUpActivity.this, Driver_or_commuter.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        btnCreateAccount.setEnabled(true);
                                        Toast.makeText(this, "Failed to save profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    });
                        } else {
                            btnCreateAccount.setEnabled(true);
                            String error = task.getException() != null
                                    ? task.getException().getMessage()
                                    : "Sign up failed";
                            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                        }
                    });
        });

        LogIn_redirect.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
