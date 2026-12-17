package com.example.sakaydabaw;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class RideCallActivity extends AppCompatActivity {

    private boolean isMuted = false;
    private boolean isSpeaker = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ride_call);

        ImageView btnBack = findViewById(R.id.btnBack);
        MaterialButton btnMute = findViewById(R.id.btnMute);
        MaterialButton btnSpeaker = findViewById(R.id.btnSpeaker);
        MaterialButton btnEndCall = findViewById(R.id.btnEndCall);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnMute != null) {
            btnMute.setOnClickListener(v -> {
                isMuted = !isMuted;
                btnMute.setText(isMuted ? "Unmute" : "Mute");
                Toast.makeText(this, isMuted ? "Microphone muted" : "Microphone unmuted", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnSpeaker != null) {
            btnSpeaker.setOnClickListener(v -> {
                isSpeaker = !isSpeaker;
                Toast.makeText(this, isSpeaker ? "Speaker on" : "Speaker off", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnEndCall != null) {
            btnEndCall.setOnClickListener(v -> {
                Toast.makeText(this, "Call ended", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}
