package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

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
    TextView tvClearAll, tvNoNotifications;
    int userId;
    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notif);

        userId = SessionManager.getInstance(this).getUserId();
        recyclerView = findViewById(R.id.recyclerNotifications);
        tvNoNotifications = findViewById(R.id.tvNoNotifications);
        tvClearAll = findViewById(R.id.tvClearAll);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        db = NotificationDatabase.getInstance(this);
        
        loadNotifications();

        tvClearAll.setOnClickListener(v -> {
            new ClearNotifBottomSheet(this::clearAllNotifications).show(getSupportFragmentManager(), "ClearNotifBottomSheet");
        });

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_notification);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_notification) return true;

            Intent intent = null;
            if (id == R.id.nav_home) {
                intent = new Intent(this, HomeActivity.class);
            } else if (id == R.id.nav_inventory) {
                intent = new Intent(this, InventoryActivity.class);
            } else if (id == R.id.nav_profile) {
                intent = new Intent(this, ProfileActivity.class);
            }

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(intent);
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v -> {
            AddItemBottomSheet addItemSheet = new AddItemBottomSheet();
            addItemSheet.setOnItemSavedListener(() -> loadNotifications());
            addItemSheet.show(getSupportFragmentManager(), "AddItemBottomSheet");
        });
    }

    private void loadNotifications() {
        Executors.newSingleThreadExecutor().execute(() -> {
            db.notificationDao().markAllAsRead(userId);
            List<NotificationEntity> notifications = db.notificationDao().getAllNotifications(userId);
            runOnUiThread(() -> {
                adapter = new NotificationAdapter(notifications);
                recyclerView.setAdapter(adapter);
                updateEmptyState(notifications.isEmpty());
            });
        });
    }

    private void updateEmptyState(boolean isEmpty) {
        if (tvNoNotifications != null) {
            tvNoNotifications.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }

    private void clearAllNotifications() {
        Executors.newSingleThreadExecutor().execute(() -> {
            db.notificationDao().markAllAsCleared(userId);
            runOnUiThread(() -> {
                adapter = new NotificationAdapter(new ArrayList<>());
                recyclerView.setAdapter(adapter);
                updateEmptyState(true);
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotifications();
        BadgeHelper.updateNotificationBadge(this, bottomNavigationView);
    }

    @Override
    protected void onPause() {
        super.onPause();
        overridePendingTransition(0, 0);
    }
}
