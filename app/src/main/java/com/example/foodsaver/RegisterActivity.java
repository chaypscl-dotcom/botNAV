package com.example.foodsaver;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText fullName, email, password, confirmPassword;
    Button createAccountButton;
    private RequestQueue requestQueue;  // For efficiency

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        // Inputs
        fullName = findViewById(R.id.fullname);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirmPassword = findViewById(R.id.confirm_password);

        // Button
        createAccountButton = findViewById(R.id.create_account);

        // Initialize RequestQueue
        requestQueue = Volley.newRequestQueue(this);

        createAccountButton.setOnClickListener(v -> {
            String fn = fullName.getText().toString().trim();
            String em = email.getText().toString().trim();
            String pw = password.getText().toString().trim();
            String cpw = confirmPassword.getText().toString().trim();

            // VALIDATION
            if (fn.isEmpty() || em.isEmpty() || pw.isEmpty() || cpw.isEmpty()) {
                Toast.makeText(RegisterActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pw.equals(cpw)) {
                Toast.makeText(RegisterActivity.this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check connectivity
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            if (activeNetwork == null || !activeNetwork.isConnected()) {
                Toast.makeText(RegisterActivity.this, "No internet connection", Toast.LENGTH_SHORT).show();
                return;
            }

            // URL to your register.php
            String url = "https://foodsaver.kesug.com/register.php";

            StringRequest request = new StringRequest(Request.Method.POST, url,
                    response -> {
                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            if (jsonResponse.has("success")) {
                                Toast.makeText(RegisterActivity.this, "Account Created!", Toast.LENGTH_SHORT).show();
                                // Redirect to HomeActivity
                                Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
                                startActivity(intent);
                                finish();
                            } else if (jsonResponse.has("error")) {
                                Toast.makeText(RegisterActivity.this, "Registration failed: " + jsonResponse.getString("error"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e("RegisterActivity", "JSON parsing error: " + e.getMessage());
                            Toast.makeText(RegisterActivity.this, "Invalid server response", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        Log.e("RegisterActivity", "Volley error: " + error.getMessage());
                        if (error.networkResponse != null) {
                            Log.e("RegisterActivity", "Status code: " + error.networkResponse.statusCode);
                            Log.e("RegisterActivity", "Response data: " + new String(error.networkResponse.data));
                        } else {
                            Log.e("RegisterActivity", "No network response (likely connection issue)");
                        }

                        // Improved Toast
                        String errorMsg = error.getMessage() != null ? error.getMessage() : "Unknown network error (check logs)";
                        Toast.makeText(RegisterActivity.this, "Network Error: " + errorMsg, Toast.LENGTH_SHORT).show();
                    }
            ) {
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("fullname", fn);  // Confirm this matches your PHP
                    params.put("email", em);
                    params.put("password", pw);
                    return params;
                }
            };

            // Add retry policy for timeouts
            request.setRetryPolicy(new DefaultRetryPolicy(
                    10000,  // 10 seconds timeout
                    DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                    DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
            ));

            requestQueue.add(request);
        });
    }
}