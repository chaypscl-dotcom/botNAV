package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class InventoryActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    InventoryAdapter adapter;
    ArrayList<InventoryItem> itemList = new ArrayList<>();

    String URL_GET = "http://10.0.2.2/foodsaver/get_items.php";
    String URL_DELETE = "http://10.0.2.2/foodsaver/delete_item.php";

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.inventory);

        userId = SessionManager.getInstance(this).getUserId();

        recyclerView = findViewById(R.id.recyclerInventory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InventoryAdapter(this, itemList);
        recyclerView.setAdapter(adapter);

        loadItems();

        adapter.setOnItemActionListener(new InventoryAdapter.OnItemActionListener() {
            @Override
            public void onEdit(InventoryItem item) {
                Intent intent = new Intent(InventoryActivity.this, EditItemActivity.class);
                intent.putExtra("item_id", item.getId());
                startActivity(intent);
            }

            @Override
            public void onDelete(InventoryItem item) {
                confirmDelete(item);
            }
        });

        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_inventory);

        nav.setOnNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                return true;
            } else if (item.getItemId() == R.id.nav_notification) {
                startActivity(new Intent(this, NotificationActivity.class));
                return true;
            } else if (item.getItemId() == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return true;
        });

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddItemActivity.class))
        );
    }

    private void loadItems() {
        StringRequest request = new StringRequest(Request.Method.POST, URL_GET,
                response -> {
                    try {
                        itemList.clear();
                        JSONArray arr = new JSONArray(response);

                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject obj = arr.getJSONObject(i);
                            InventoryItem item = new InventoryItem(
                                    obj.getInt("id"),
                                    obj.getString("name"),
                                    obj.getString("food_type"),
                                    obj.getString("expiry_date"),
                                    obj.getString("image")
                            );
                            itemList.add(item);
                        }
                        adapter.notifyDataSetChanged();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Load failed", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> map = new HashMap<>();
                map.put("user_id", String.valueOf(userId));
                return map;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void confirmDelete(InventoryItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Item")
                .setMessage("Delete " + item.getName() + "?")
                .setPositiveButton("Delete", (d, w) -> deleteItem(item.getId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteItem(int id) {
        StringRequest request = new StringRequest(Request.Method.POST, URL_DELETE,
                response -> {
                    Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
                    loadItems();
                },
                error -> Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> map = new HashMap<>();
                map.put("id", String.valueOf(id));
                return map;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
