package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    InventoryAdapter adapter;
    List<InventoryItem> itemList = new ArrayList<>();
    int userId;
    EditText etSearch;
    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.inventory);

        // 🔐 Load user ID from session
        SessionManager sessionManager = SessionManager.getInstance(this);
        userId = sessionManager.getUserId();

        if (userId <= 0) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        // 📋 UI Setup
        etSearch = findViewById(R.id.etSearch);
        recyclerView = findViewById(R.id.recyclerInventory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InventoryAdapter(this, itemList);
        recyclerView.setAdapter(adapter);

        // 🔍 Search Bar Logic
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 🔗 Connect Adapter Buttons
        adapter.setOnItemActionListener(new InventoryAdapter.OnItemActionListener() {
            @Override
            public void onEdit(InventoryItem item) {
                AddItemBottomSheet sheet = AddItemBottomSheet.newInstance(
                        item.getId(),
                        item.getName(),
                        item.getType(),
                        item.getExpiry(),
                        item.getImage() 
                );
                sheet.setOnItemSavedListener(() -> loadItems());
                sheet.show(getSupportFragmentManager(), "AddItemBottomSheet");
            }

            @Override
            public void onDelete(InventoryItem item) {
                showDeleteConfirmation(item);
            }
        });

        loadItems();

        // ➕ FAB
        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v -> {
                AddItemBottomSheet sheet = new AddItemBottomSheet();
                sheet.setOnItemSavedListener(() -> loadItems());
                sheet.show(getSupportFragmentManager(), "AddItemBottomSheet");
        });

        // 🔽 Bottom Navigation
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_inventory);

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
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
        });
    }

    private void showDeleteConfirmation(InventoryItem item) {
        DeleteConfirmationBottomSheet sheet = new DeleteConfirmationBottomSheet(
                item.getName(),
                () -> deleteItem(item.getId())
        );
        sheet.show(getSupportFragmentManager(), "DeleteConfirmationBottomSheet");
    }

    private void loadItems() {
        String url = "http://10.0.2.2/api/get_item.php?user_id=" + userId;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    itemList.clear();

                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            itemList.add(new InventoryItem(
                                    obj.getInt("id"),
                                    obj.getString("name"),
                                    obj.getString("food_type"),
                                    obj.getString("expiry_date"),
                                    obj.optString("image_path", "")
                            ));
                        }

                        Collections.sort(itemList, (o1, o2) -> Integer.compare(o1.getDaysLeft(), o2.getDaysLeft()));

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    adapter.updateList(itemList);
                    
                    // 🔥 Handle search from notification
                    String query = getIntent().getStringExtra("search_query");
                    if (query != null) {
                        etSearch.setText(query);
                        adapter.filter(query);
                        getIntent().removeExtra("search_query"); // Clear it so it doesn't search again on rotate
                    } else {
                        adapter.filter(etSearch.getText().toString());
                    }
                },
                error ->
                        Toast.makeText(this, "Failed to load items", Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }

    public void deleteItem(int itemId) {
        String url = "http://10.0.2.2/api/delete_items.php";

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
                    loadItems();
                },
                error ->
                        Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(itemId));
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItems();
        BadgeHelper.updateNotificationBadge(this, bottomNavigationView);
    }
}
