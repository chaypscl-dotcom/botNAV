package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    ExpiringAdapter adapter;

    TextView tvTotalItems, tvExpiredItems, view6;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);

        // ===== SUMMARY TEXTVIEWS =====
        tvTotalItems = findViewById(R.id.tvTotalItems);
        tvExpiredItems = findViewById(R.id.tvExpiredItems);
        view6 = findViewById(R.id.tvExpiringSoon);

        // ===== RECYCLER VIEW =====
        RecyclerView recyclerExpiring = findViewById(R.id.recyclerExpiring);
        adapter = new ExpiringAdapter();
        recyclerExpiring.setLayoutManager(
                new LinearLayoutManager(this)
        );
        recyclerExpiring.setAdapter(adapter);

        // ===== BOTTOM NAV =====
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) return true;
            if (itemId == R.id.nav_inventory) {
                startActivity(new Intent(this, InventoryActivity.class));
                return true;
            }
            if (itemId == R.id.nav_notification) {
                startActivity(new Intent(this, NotificationActivity.class));
                return true;
            }
            if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddItemActivity.class))
        );

        // ===== LOAD DATA =====
        loadExpiringItems();
        loadItemCounts(); // 👈 NEW
    }

    private void loadExpiringItems() {
        String url = "http://10.0.2.2/api/get_expiring_items.php";
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    List<ItemEntity> list = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            list.add(new ItemEntity(
                                    obj.getString("name"),
                                    obj.getString("expiry_date")
                            ));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    adapter.setItems(list);
                },
                error -> error.printStackTrace()
        );

        queue.add(request);
    }

    // ===== NEW METHOD =====
    private void loadItemCounts() {
        String url = "http://10.0.2.2/api/get_item_counts.php";
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        tvTotalItems.setText(response.getInt("total") + "");
                        tvExpiredItems.setText(response.getInt("expired") + " (in)");
                        view6.setText(response.getInt("soon") + " items");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> error.printStackTrace()
        );

        queue.add(request);
    }
}
