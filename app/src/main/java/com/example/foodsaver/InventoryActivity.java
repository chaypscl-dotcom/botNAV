package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class InventoryActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    InventoryAdapter adapter;
    List<InventoryItem> itemList = new ArrayList<>();
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.inventory);

        // 🔐 GET LOGGED-IN USER ID
        SessionManager sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();

        if (userId == 0) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        // 📋 RECYCLERVIEW SETUP
        recyclerView = findViewById(R.id.recyclerInventory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InventoryAdapter(this, itemList);
        recyclerView.setAdapter(adapter);

        loadItems();

        // ➕ FAB
        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(view -> {
            startActivity(new Intent(InventoryActivity.this, AddItemActivity.class));
        });

        // 🔽 BOTTOM NAVIGATION (UNCHANGED)
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_inventory);

        bottomNavigationView.setOnNavigationItemSelectedListener(
                new BottomNavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        int itemId = item.getItemId();
                        if (itemId == R.id.nav_home) {
                            startActivity(new Intent(InventoryActivity.this, HomeActivity.class));
                            return true;
                        } else if (itemId == R.id.nav_inventory) {
                            return true;
                        } else if (itemId == R.id.nav_notification) {
                            startActivity(new Intent(InventoryActivity.this, NotificationActivity.class));
                            return true;
                        } else if (itemId == R.id.nav_profile) {
                            startActivity(new Intent(InventoryActivity.this, ProfileActivity.class));
                            return true;
                        }
                        return false;
                    }
                });
    }

    // 🌐 LOAD ITEMS FROM MYSQL
    private void loadItems() {

        String url = "http://10.0.2.2/api/get_item.php?user_id=" + userId;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    itemList.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            itemList.add(new InventoryItem(
                                    obj.getInt("id"),
                                    obj.getString("name"),
                                    obj.getString("food_type"),
                                    obj.getString("expiry_date"),
                                    obj.optString("photo", "")
                            ));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    adapter.notifyDataSetChanged();
                },
                error -> Toast.makeText(
                        InventoryActivity.this,
                        "Failed to load items",
                        Toast.LENGTH_SHORT
                ).show()
        );

        Volley.newRequestQueue(this).add(request);
    }
}
