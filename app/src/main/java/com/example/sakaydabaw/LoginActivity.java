package com.example.sakaydabaw;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class LoginActivity extends AppCompatActivity {

    EditText email_input, password_input;
    TextView SignUp_redirect;
    Button btnLogIn;
    MaterialButton btnForgotPassword;
    ImageView btnGoogle, btnFacebook;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

       SignUp_redirect = findViewById(R.id.SignUp_redirect);
       email_input = findViewById(R.id.email_input);
       password_input = findViewById(R.id.password_input);
       btnLogIn = findViewById(R.id.btnLogIn);
       btnForgotPassword = findViewById(R.id.btnForgotPassword);
       btnGoogle = findViewById(R.id.btnGoogle);
       btnFacebook = findViewById(R.id.btnFacebook);

       btnLogIn.setOnClickListener(v -> {

           String email = email_input.getText().toString();
           String password =  password_input.getText().toString();

           startActivity(new Intent(LoginActivity.this, Driver_or_commuter.class));
           finish();

           Log.i("Test Credentials",
                   "email: " + email+ "and password: " +password
           );

       });
    btnGoogle.setOnClickListener(v ->
                   Toast.makeText(this, "Google login (demo)",
                           Toast.LENGTH_SHORT).show()
           );

           btnFacebook.setOnClickListener(v ->
                Toast.makeText(this, "Facebook login (demo)",
                        Toast.LENGTH_SHORT).show()
           );
    }
}