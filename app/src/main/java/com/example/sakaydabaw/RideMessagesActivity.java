package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RideMessagesActivity extends AppCompatActivity {

    private LinearLayout chatMessagesContainer;
    private ScrollView scrollViewChat;
    private EditText etMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ride_messages);

        ImageView btnBack = findViewById(R.id.btnBack);
        MaterialButton btnCallDriver = findViewById(R.id.btnCallDriver);
        MaterialButton btnQuick1 = findViewById(R.id.btnQuick1);
        MaterialButton btnQuick2 = findViewById(R.id.btnQuick2);
        MaterialButton btnSend = findViewById(R.id.btnSend);
        etMessage = findViewById(R.id.etMessage);
        chatMessagesContainer = findViewById(R.id.chatMessagesContainer);
        scrollViewChat = findViewById(R.id.scrollViewChat);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnCallDriver != null) {
            btnCallDriver.setOnClickListener(v -> {
                Intent intent = new Intent(RideMessagesActivity.this, RideCallActivity.class);
                startActivity(intent);
            });
        }

        if (btnQuick1 != null) {
            btnQuick1.setOnClickListener(v -> {
                if (etMessage != null) etMessage.setText("I'm here");
            });
        }

        if (btnQuick2 != null) {
            btnQuick2.setOnClickListener(v -> {
                if (etMessage != null) etMessage.setText("I'll be there shortly");
            });
        }

        if (btnSend != null) {
            btnSend.setOnClickListener(v -> {
                if (etMessage != null) {
                    String text = etMessage.getText().toString().trim();
                    if (!text.isEmpty()) {
                        addUserMessage(text);
                        etMessage.setText("");
                    } else {
                        Toast.makeText(this, "Please type a message", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    private void addUserMessage(String text) {
        if (chatMessagesContainer == null) return;

        LinearLayout bubble = new LinearLayout(this);
        bubble.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) bubble.getLayoutParams()).gravity = Gravity.END;
        ((LinearLayout.LayoutParams) bubble.getLayoutParams()).setMargins(0, 0, 0, 4);
        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setBackgroundResource(R.drawable.bg_promo);
        bubble.setPadding(32, 24, 32, 24);

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(getResources().getColor(android.R.color.white));
        tv.setTextSize(14f);
        bubble.addView(tv);

        TextView tvTime = new TextView(this);
        String timeStr = new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date());
        tvTime.setText("You • " + timeStr);
        tvTime.setTextColor(getResources().getColor(R.color.text_hint_gray));
        tvTime.setTextSize(10f);
        LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        timeParams.gravity = Gravity.END;
        timeParams.setMargins(0, 0, 0, 24);
        tvTime.setLayoutParams(timeParams);

        chatMessagesContainer.addView(bubble);
        chatMessagesContainer.addView(tvTime);

        if (scrollViewChat != null) {
            scrollViewChat.post(() -> scrollViewChat.fullScroll(ScrollView.FOCUS_DOWN));
        }
    }
}
