package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class Driver_or_commuter extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.driver_or_commuter);

        Button btnDriver = findViewById(R.id.btnDriver);
        Button btnCommuter = findViewById(R.id.btnCommuter);

        // Driver -> Driver Dashboard
        btnDriver.setOnClickListener(v -> {
            Intent intent = new Intent(Driver_or_commuter.this,DriverHomeActivity.class);
            startActivity(intent);
        });

        // Commuter -> Commuter Dashboard
        btnCommuter.setOnClickListener(v -> {
            Intent intent = new Intent(Driver_or_commuter.this, DashboardActivity.class);
            startActivity(intent);
        });
    }
}