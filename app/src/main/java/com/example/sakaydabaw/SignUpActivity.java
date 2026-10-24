package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    EditText FullName_input, Phone_input, Email_input, Password_input, ConfirmPassword_input;
    CheckBox checkbox;
    Button btnCreateAccount;
    ImageButton btnBack;
    TextView LogIn_redirect;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        
        FullName_input = findViewById(R.id.FullName_input);
        Phone_input = findViewById(R.id.Phone_input);
        Email_input = findViewById(R.id.Email_input);
        Password_input = findViewById(R.id.Password_input);
        ConfirmPassword_input = findViewById(R.id.ConfirmPassword_input);
        checkbox = findViewById(R.id.checkbox);
        btnCreateAccount =findViewById(R.id.btnCreateAccount);
        btnBack = findViewById(R.id.btnBack);
        LogIn_redirect = findViewById(R.id.LogIn_redirect);

        btnBack.setOnClickListener(v -> finish());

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

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!checkbox.isChecked()) {
                Toast.makeText(this, "Please agree to the Terms & Privacy Policy", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            finish();

        });

        LogIn_redirect.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();

        });
    }
}