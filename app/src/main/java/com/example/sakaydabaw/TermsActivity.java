package com.example.sakaydabaw;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class TermsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms);

        MaterialButton btnContinue = findViewById(R.id.btnContinueTerms);
        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> finish());
        }
    }
}
