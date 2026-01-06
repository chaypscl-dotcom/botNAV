package com.example.foodsaver;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class EditProfileBottomSheet extends BottomSheetDialogFragment {

    private EditText etName, etEmail;
    private Button btnSave, btnCancel;
    private int userId;

    private static final String UPDATE_PROFILE_URL = ApiConfig.BASE_URL + "update_profile.php";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.edit_profile_sheet, container, false);

        etName = view.findViewById(R.id.etName);
        etEmail = view.findViewById(R.id.etEmail);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);

        loadUserData();

        btnCancel.setOnClickListener(v -> dismiss());
        btnSave.setOnClickListener(v -> attemptUpdate());

        return view;
    }

    private void loadUserData() {
        // 🔥 Use SessionManager to get the correct User ID
        SessionManager sessionManager = SessionManager.getInstance(requireContext());
        userId = sessionManager.getUserId();
        
        // Use FoodSaverPrefs only for display names if that's where you store them, 
        // but it's safer to use the same logic consistently.
        SharedPreferences prefs = requireContext().getSharedPreferences("FoodSaverPrefs", android.content.Context.MODE_PRIVATE);
        etName.setText(prefs.getString("name", ""));
        etEmail.setText(prefs.getString("email", ""));
    }

    private void attemptUpdate() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (userId <= 0) {
            Toast.makeText(requireContext(), "Error: User not logged in correctly", Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        ConnectivityManager cm = (ConnectivityManager) requireContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        if (activeNetwork == null || !activeNetwork.isConnected()) {
            Toast.makeText(requireContext(), "No internet connection", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(Request.Method.POST, UPDATE_PROFILE_URL,
                response -> {
                    Log.d("EditProfile", "Raw response: " + response);
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            saveToPrefs(name, email);
                            Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                            dismiss();
                        } else {
                            Toast.makeText(requireContext(), json.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Log.e("EditProfile", "JSON error: " + e.getMessage());
                        Toast.makeText(requireContext(), "Server error. Please check your PHP file.", Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Log.e("EditProfile", "Volley error", error);
                    Toast.makeText(requireContext(), "Network error. Please try again.", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("fullname", name);
                params.put("email", email);
                return params;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void saveToPrefs(String name, String email) {
        SharedPreferences.Editor editor = requireContext().getSharedPreferences("FoodSaverPrefs", android.content.Context.MODE_PRIVATE).edit();
        editor.putString("name", name);
        editor.putString("email", email);
        editor.apply();
    }
}
