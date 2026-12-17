package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        Button btnSignUp = findViewById(R.id.btnSignUp);
        Button btnLogIn = findViewById(R.id.btnLogIn);

        if (btnSignUp != null) {
            btnSignUp.setOnClickListener(v -> {
                startActivity(new Intent(WelcomeActivity.this, SignUpActivity.class));
            });
        }

        if (btnLogIn != null) {
            btnLogIn.setOnClickListener(v -> {
                startActivity(new Intent(WelcomeActivity.this, LoginActivity.class));
            });
        }
    }
}
