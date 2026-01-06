package com.example.foodsaver;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AddItemActivity extends AppCompatActivity {

    // UI
    private EditText itemName, expiryDate;
    private Spinner foodType;
    private Button btnUpload, btnAdd, btnCancel;

    // Image
    private Uri imageUri;

    // User
    private int userId;

    // API
    private static final String ADD_ITEM_URL =
            "http://foodsaver.atwebpages.com/add_item.php"; // emulator

    // Image picker
    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imageUri = uri;
                    Toast.makeText(this, "Photo selected", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_item);

        initViews();
        loadUser();
        setupSpinner();
        setupDatePicker();
        setupButtons();
        setupBottomNavigation();
    }

    // ---------------- INIT ----------------

    private void initViews() {
        itemName = findViewById(R.id.itemName);
        expiryDate = findViewById(R.id.expiryDate);
        foodType = findViewById(R.id.foodType);
        btnUpload = findViewById(R.id.btnUpload);
        btnAdd = findViewById(R.id.btnAdd);
        btnCancel = findViewById(R.id.btnCancel);

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v ->
                Toast.makeText(this, "Already on Add Item", Toast.LENGTH_SHORT).show()
        );
    }

    private void loadUser() {
        SharedPreferences prefs = getSharedPreferences("FoodSaverPrefs", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    // ---------------- UI SETUP ----------------

    private void setupSpinner() {
        String[] foodTypes = {
                "Dairy", "Meat", "Vegetable", "Fruit", "Grains", "Others"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                foodTypes
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        foodType.setAdapter(adapter);
    }

    private void setupDatePicker() {
        expiryDate.setFocusable(false);
        expiryDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(
                    this,
                    (view, year, month, day) ->
                            expiryDate.setText(year + "-" + (month + 1) + "-" + day),
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            ).show();
        });
    }

    private void setupButtons() {
        btnUpload.setOnClickListener(v -> imagePicker.launch("image/*"));

        btnAdd.setOnClickListener(v -> uploadItem());

        btnCancel.setOnClickListener(v -> finish());
    }

    // ---------------- NETWORK ----------------

    private void uploadItem() {
        String name = itemName.getText().toString().trim();
        String type = foodType.getSelectedItem().toString();
        String expiry = expiryDate.getText().toString().trim();

        if (name.isEmpty() || expiry.isEmpty()) {
            Toast.makeText(this, "Please complete required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                ADD_ITEM_URL,
                response -> {
                    Toast.makeText(this, "Item added successfully", Toast.LENGTH_LONG).show();
                    finish();
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("name", name);
                params.put("type", type);
                params.put("expiry", expiry);
                params.put("image", imageUri != null ? imageUri.toString() : "");
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    // ---------------- NAVIGATION ----------------

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                return true;
            } else if (id == R.id.nav_inventory) {
                startActivity(new Intent(this, InventoryActivity.class));
                return true;
            } else if (id == R.id.nav_notification) {
                startActivity(new Intent(this, NotificationActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }
}
