package com.example.foodsaver;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    EditText emailInput, passwordInput;
    Button loginButton, createAccountButton;
    TextView forgotPasswordText;
    private static final String TAG = "MainActivity";

    private final ActivityResultLauncher<String[]> requestPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {
                // Permissions handled
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (SessionManager.getInstance(this).isLoggedIn()) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        
        checkAndRequestPermissions();

        emailInput = findViewById(R.id.editTextTextEmailAddress);
        passwordInput = findViewById(R.id.editTextTextPassword);
        loginButton = findViewById(R.id.button);
        createAccountButton = findViewById(R.id.button2);
        forgotPasswordText = findViewById(R.id.textView3);

        loginButton.setOnClickListener(v -> attemptLogin());
        createAccountButton.setOnClickListener(v -> new RegisterDialogFragment().show(getSupportFragmentManager(), "RegisterDialog"));
        forgotPasswordText.setOnClickListener(v -> showForgotPasswordDialog());
    }

    private void checkAndRequestPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.CAMERA);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
        if (!permissionsNeeded.isEmpty()) {
            requestPermissionsLauncher.launch(permissionsNeeded.toArray(new String[0]));
        }
    }

    private void showForgotPasswordDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_forgot_password, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        EditText etEmail = dialogView.findViewById(R.id.etForgotEmail);
        Button btnSend = dialogView.findViewById(R.id.btnSendCode);
        ProgressBar progressBar = dialogView.findViewById(R.id.progressBar);

        btnSend.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Please enter a valid email");
                return;
            }
            requestResetLink(email, dialog, btnSend, progressBar);
        });
        dialog.show();
    }

    private void requestResetLink(String email, AlertDialog dialog, Button btnSend, ProgressBar progressBar) {
        btnSend.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        String url = ApiConfig.BASE_URL + "forgot_password.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    runOnUiThread(() -> {
                        btnSend.setEnabled(true);
                        progressBar.setVisibility(View.GONE);
                        try {
                            JSONObject json = new JSONObject(response);
                            if (json.getBoolean("success")) {
                                dialog.dismiss();
                                String resetLink = json.getString("reset_link");
                                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(resetLink));
                                startActivity(browserIntent);
                                Toast.makeText(this, "Opening browser to reset password...", Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show();
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "JSON Parsing Error: " + e.getMessage() + " | Server Response: " + response);
                            Toast.makeText(this, "An error occurred. Check logs for details.", Toast.LENGTH_LONG).show();
                        }
                    });
                },
                error -> {
                    runOnUiThread(() -> {
                        btnSend.setEnabled(true);
                        progressBar.setVisibility(View.GONE);
                        Log.e(TAG, "Volley Timeout Error: " + error.toString());
                        Toast.makeText(this, "Server timed out or is unavailable.", Toast.LENGTH_SHORT).show();
                    });
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(20000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        Volley.newRequestQueue(this).add(request);
    }

    private void attemptLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = ApiConfig.BASE_URL + "login.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    runOnUiThread(() -> {
                        try {
                            JSONObject json = new JSONObject(response);
                            if (json.getBoolean("success")) {
                                int userId = json.getInt("user_id");
                                String name = json.getString("name");
                                String userEmail = json.getString("email");
                                
                                SessionManager.getInstance(this).saveUserId(userId);

                                SharedPreferences.Editor editor = getSharedPreferences("FoodSaverPrefs", MODE_PRIVATE).edit();
                                editor.putInt("user_id", userId);
                                editor.putString("name", name);
                                editor.putString("email", userEmail);
                                editor.apply();

                                Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(this, HomeActivity.class));
                                finish();
                            } else {
                                Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            Toast.makeText(this, "Response Error", Toast.LENGTH_SHORT).show();
                        }
                    });
                },
                error -> {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Network Error", Toast.LENGTH_SHORT).show();
                    });
                }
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
