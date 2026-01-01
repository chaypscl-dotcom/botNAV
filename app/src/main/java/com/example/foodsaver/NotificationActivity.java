package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class NotificationActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    NotificationAdapter adapter;
    NotificationDatabase db;
    TextView tvClearAll;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notif);

        userId = SessionManager.getInstance(this).getUserId();
        recyclerView = findViewById(R.id.recyclerNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        tvClearAll = findViewById(R.id.tvClearAll);
        db = NotificationDatabase.getInstance(this);
        
        loadNotifications();

        tvClearAll.setOnClickListener(v -> {
            new ClearNotifBottomSheet(this::clearAllNotifications).show(getSupportFragmentManager(), "ClearNotifBottomSheet");
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_notification);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                return true;
            }
            if (id == R.id.nav_inventory) {
                startActivity(new Intent(this, InventoryActivity.class));
                return true;
            }
            if (id == R.id.nav_notification) return true;
            if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v ->
                AddItemHelper.openAddItem(this)
        );
    }

    private void loadNotifications() {
        Executors.newSingleThreadExecutor().execute(() -> {
            db.notificationDao().markAllAsRead(userId); // 🔥 User specific
            List<NotificationEntity> notifications = db.notificationDao().getAllNotifications(userId); // 🔥 User specific
            runOnUiThread(() -> {
                adapter = new NotificationAdapter(notifications);
                recyclerView.setAdapter(adapter);
            });
        });
    }

    private void clearAllNotifications() {
        Executors.newSingleThreadExecutor().execute(() -> {
            db.notificationDao().deleteAll(userId); // 🔥 User specific
            runOnUiThread(() -> {
                adapter = new NotificationAdapter(new ArrayList<>());
                recyclerView.setAdapter(adapter);
            });
        });
    }
}
