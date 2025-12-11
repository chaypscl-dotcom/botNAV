package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText etFull, etEmail, etPass, etConfirmPass;
    Button createAccountButton;

    // TODO: Replace with your actual server IP. 10.0.2.2 is the localhost alias for Android Emulator.
    // If testing on a real device, use your machine's local IP (e.g., 192.168.x.x).
    String URL = "http://192.168.254.164/foodsaver/register.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register); // your layout

        // Initialize views
        etFull = findViewById(R.id.fullname);
        etEmail = findViewById(R.id.email);
        etPass = findViewById(R.id.password);
        etConfirmPass = findViewById(R.id.confirm_password); // new field
        createAccountButton = findViewById(R.id.create_account);

        // Button click
        createAccountButton.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {

        String fullname = etFull.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPass.getText().toString().trim();
        String confirmPassword = etConfirmPass.getText().toString().trim();

        // Validate fields
        if(fullname.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if(!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        // Send to server
        StringRequest request = new StringRequest(Request.Method.POST, URL,
                response -> {
                    switch (response) {
                        case "success":
                            Toast.makeText(this, "Account Registered!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(this, MainActivity.class));
                            finish();
                            break;

                        case "exists":
                            Toast.makeText(this, "Email already exists!", Toast.LENGTH_SHORT).show();
                            break;

                        default:
                            Toast.makeText(this, "Registration Failed", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("fullname", fullname);
                params.put("email", email);
                params.put("password", password);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
