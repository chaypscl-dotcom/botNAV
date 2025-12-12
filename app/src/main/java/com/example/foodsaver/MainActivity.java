package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    EditText emailInput, passwordInput;
    Button loginButton, createAccountButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Handles window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // INPUT FIELDS
        emailInput = findViewById(R.id.editTextTextEmailAddress);
        passwordInput = findViewById(R.id.editTextTextPassword);

        // BUTTONS
        loginButton = findViewById(R.id.button);
        createAccountButton = findViewById(R.id.button2);

        // LOGIN BUTTON → Connect to PHP
        loginButton.setOnClickListener(v -> attemptLogin());

        // CREATE ACCOUNT BUTTON → Go to register screen
        createAccountButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void attemptLogin() {

        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // VALIDATION
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // URL to your login.php
        String url = "https://foodsaver.kesug.com/login.php"; // CHANGE THIS

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {

                    switch (response) {
                        case "success":
                            Toast.makeText(MainActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();

                            // Go to home page after login
                            Intent intent = new Intent(MainActivity.this, GetStat1Activity.class);
                            startActivity(intent);
                            finish();
                            break;

                        case "wrong_password":
                            Toast.makeText(MainActivity.this, "Incorrect Password", Toast.LENGTH_SHORT).show();
                            break;

                        case "no_user":
                            Toast.makeText(MainActivity.this, "Email Not Registered", Toast.LENGTH_SHORT).show();
                            break;

                        default:
                            Toast.makeText(MainActivity.this, "Server Error: " + response, Toast.LENGTH_SHORT).show();
                            break;
                    }

                },
                error -> Toast.makeText(MainActivity.this, "Network Error", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("password", password);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
