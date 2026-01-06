package com.example.foodsaver;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class EditItemActivity extends AppCompatActivity {

    private EditText itemName, expiryDate;
    private Spinner foodType;
    private Button btnUpload, btnUpdate, btnCancel;
    private Uri imageUri;

    private int itemId;
    private int userId;

    private static final String UPDATE_URL = ApiConfig.BASE_URL + "update_item.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_item);   // ✔ same layout

        initViews();
        loadUserId();
        loadItemData();
        setupSpinner();
        setupDatePicker();
        setupButtons();
    }

    private void initViews() {
        itemName = findViewById(R.id.itemName);
        expiryDate = findViewById(R.id.expiryDate);
        foodType = findViewById(R.id.foodType);
        btnUpload = findViewById(R.id.btnUpload);
        btnCancel = findViewById(R.id.btnCancel);
        btnUpdate = findViewById(R.id.btnAdd);   // reuse button — rename text

        btnUpdate.setText("Update Item");
    }

    private void loadUserId() {
        SharedPreferences prefs = getSharedPreferences("FoodSaverPrefs", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);
    }

    private void loadItemData() {
        itemId = getIntent().getIntExtra("item_id", -1);
        String name = getIntent().getStringExtra("item_name");
        String type = getIntent().getStringExtra("item_type");
        String expiry = getIntent().getStringExtra("item_expiry");

        itemName.setText(name);
        expiryDate.setText(expiry);

        // set spinner type
        String[] foodTypes = {"Dairy","Meat","Vegetable","Fruit","Grains","Others"};
        for (int i = 0; i < foodTypes.length; i++) {
            if (foodTypes[i].equals(type)) {
                foodType.setSelection(i);
                break;
            }
        }
    }

    private void setupSpinner() {
        String[] foodTypes = {"Dairy", "Meat", "Vegetable", "Fruit", "Grains", "Others"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, foodTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        foodType.setAdapter(adapter);
    }

    private void setupDatePicker() {
        expiryDate.setFocusable(false);
        expiryDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(
                    this,
                    (view, year, month, day) -> expiryDate.setText(year + "-" + (month + 1) + "-" + day),
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            ).show();
        });
    }

    private void setupButtons() {

        btnUpload.setOnClickListener(v ->
                Toast.makeText(this, "Image update not implemented yet", Toast.LENGTH_SHORT).show()
        );

        btnUpdate.setOnClickListener(v -> updateItem());

        btnCancel.setOnClickListener(v -> finish());
    }

    private void updateItem() {

        String name = itemName.getText().toString().trim();
        String type = foodType.getSelectedItem().toString();
        String expiry = expiryDate.getText().toString().trim();

        if (name.isEmpty() || expiry.isEmpty()) {
            Toast.makeText(this, "Complete all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                UPDATE_URL,
                response -> {
                    Toast.makeText(this, "Item updated!", Toast.LENGTH_LONG).show();
                    finish();
                },
                error -> Toast.makeText(this, "Update failed: " + error.getMessage(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("item_id", String.valueOf(itemId));
                params.put("user_id", String.valueOf(userId));
                params.put("name", name);
                params.put("type", type);
                params.put("expiry", expiry);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
