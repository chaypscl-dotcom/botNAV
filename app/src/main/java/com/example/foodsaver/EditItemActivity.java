package com.example.foodsaver;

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

public class EditItemActivity extends AppCompatActivity {

    EditText etName, etExpiry;
    Button btnUpdate;
    int itemId;

    String URL_UPDATE = "http://10.0.2.2/foodsaver/update_item.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_item);

        itemId = getIntent().getIntExtra("item_id", -1);

        etName = findViewById(R.id.etEditName);
        etExpiry = findViewById(R.id.etEditExpiry);
        btnUpdate = findViewById(R.id.btnUpdate);

        btnUpdate.setOnClickListener(v -> updateItem());
    }

    private void updateItem() {
        StringRequest request = new StringRequest(Request.Method.POST, URL_UPDATE,
                response -> {
                    Toast.makeText(this, "Item updated", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> map = new HashMap<>();
                map.put("id", String.valueOf(itemId));
                map.put("name", etName.getText().toString());
                map.put("expiry_date", etExpiry.getText().toString());
                return map;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
