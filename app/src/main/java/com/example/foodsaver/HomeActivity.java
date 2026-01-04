package com.example.foodsaver;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import androidx.work.WorkManager;
import androidx.work.PeriodicWorkRequest;
import androidx.work.ExistingPeriodicWorkPolicy;

import java.util.concurrent.TimeUnit;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    ExpiringAdapter adapter;
    TextView tvTotalItems, tvExpiredItems, view6, textView6, tvExpiringSoon;
    Button btnAllowNotifications;
    int userId;
    BottomNavigationView bottomNavigationView;
    PieChartView pieChart;
    LinearLayout legendContainer;
    int totalCount = 0;
    int expiringCount = 0;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    btnAllowNotifications.setVisibility(View.GONE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);

        userId = SessionManager.getInstance(this).getUserId();
        if (userId == -1) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "expiry_check",
                ExistingPeriodicWorkPolicy.REPLACE,
                new PeriodicWorkRequest.Builder(NotificationWorker.class, 1, TimeUnit.DAYS).build()
        );

        tvTotalItems = findViewById(R.id.tvTotalItems);
        tvExpiredItems = findViewById(R.id.tvExpiredItems);
        view6 = findViewById(R.id.view6);
        textView6 = findViewById(R.id.textView6);
        tvExpiringSoon = findViewById(R.id.tvExpiringSoon);
        pieChart = findViewById(R.id.pieChartDistribution);
        legendContainer = findViewById(R.id.legendContainer);
        btnAllowNotifications = findViewById(R.id.btnAllowNotifications);

        displayUserName();
        checkNotificationPermission();

        btnAllowNotifications.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        });

        RecyclerView recyclerExpiring = findViewById(R.id.recyclerExpiring);
        adapter = new ExpiringAdapter();
        recyclerExpiring.setLayoutManager(new LinearLayoutManager(this));
        recyclerExpiring.setAdapter(adapter);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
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

        findViewById(R.id.fab_add).setOnClickListener(v -> {
            showChooseMethodSheet();
        });

        loadData();
    }

    private void showChooseMethodSheet() {
        ChooseAddMethodBottomSheet chooseSheet = new ChooseAddMethodBottomSheet();
        chooseSheet.setOnMethodSelectedListener(new ChooseAddMethodBottomSheet.OnMethodSelectedListener() {
            @Override
            public void onManualEntry() {
                AddItemBottomSheet sheet = new AddItemBottomSheet();
                sheet.setOnItemSavedListener(HomeActivity.this::loadData);
                sheet.show(getSupportFragmentManager(), "AddItemBottomSheet");
            }

            @Override
            public void onBarcodeScanner() {
                BarcodeScannerBottomSheet sheet = new BarcodeScannerBottomSheet();
                sheet.setOnItemSavedListener(HomeActivity.this::loadData);
                sheet.show(getSupportFragmentManager(), "BarcodeScannerBottomSheet");
            }
        });
        chooseSheet.show(getSupportFragmentManager(), "ChooseAddMethodBottomSheet");
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) 
                    == PackageManager.PERMISSION_GRANTED) {
                btnAllowNotifications.setVisibility(View.GONE);
            } else {
                btnAllowNotifications.setVisibility(View.VISIBLE);
            }
        } else {
            btnAllowNotifications.setVisibility(View.GONE);
        }
    }

    private void loadData() {
        if (userId == -1) return;
        displayUserName();
        loadItemCounts(); 
        loadExpiringItems();
        loadFoodDistribution();
        BadgeHelper.updateNotificationBadge(this, bottomNavigationView);
    }

    private void displayUserName() {
        SharedPreferences prefs = getSharedPreferences("FoodSaverPrefs", MODE_PRIVATE);
        String name = prefs.getString("name", "User");
        if (textView6 != null) textView6.setText("Hello " + name + ", what are we saving today?");
    }

    private void loadExpiringItems() {
        String url = "http://10.0.2.2/api/get_expiring_items.php?user_id=" + userId;
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    List<ItemEntity> list = new ArrayList<>();
                    expiringCount = response.length();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            list.add(new ItemEntity(obj.getString("name"), obj.getString("expiry_date")));
                        } catch (Exception e) { e.printStackTrace(); }
                    }
                    adapter.setItems(list);
                    updateExpiringTitle();
                },
                error -> {
                    expiringCount = 0;
                    adapter.setItems(new ArrayList<>()); // 🔥 Clear list on error
                    updateExpiringTitle();
                }
        );
        request.setShouldCache(false); // 🔥 Disable caching
        Volley.newRequestQueue(this).add(request);
    }

    private void loadItemCounts() {
        String url = "http://10.0.2.2/api/get_item_counts.php?user_id=" + userId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        totalCount = response.getInt("total");
                        int expired = response.getInt("expired");
                        int expSoon = response.getInt("expiring_soon");

                        setStyledCount(tvTotalItems, "Total Items", String.valueOf(totalCount), Color.parseColor("#388E3C"));
                        setStyledCount(tvExpiredItems, "Expired Items", String.valueOf(expired), Color.parseColor("#D32F2F"));
                        setStyledCount(view6, "Expiring Soon", String.valueOf(expSoon), Color.parseColor("#F57C00"));
                        updateExpiringTitle();
                    } catch (Exception e) { e.printStackTrace(); }
                },
                error -> {
                    totalCount = 0;
                    updateExpiringTitle();
                }
        );
        request.setShouldCache(false); // 🔥 Disable caching
        Volley.newRequestQueue(this).add(request);
    }

    private void updateExpiringTitle() {
        if (tvExpiringSoon == null) return;
        if (totalCount == 0) {
            tvExpiringSoon.setText("No Items");
        } else if (expiringCount == 0) {
            tvExpiringSoon.setText("Everything is Fresh");
        } else {
            tvExpiringSoon.setText("Expiring Soon");
        }
    }

    private void loadFoodDistribution() {
        String url = "http://10.0.2.2/api/get_item.php?user_id=" + userId;
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    Map<String, Integer> typeCounts = new HashMap<>();
                    int totalItems = response.length();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            String type = obj.getString("food_type");
                            typeCounts.put(type, typeCounts.getOrDefault(type, 0) + 1);
                        } catch (Exception e) { e.printStackTrace(); }
                    }

                    List<PieChartView.PieEntry> entries = new ArrayList<>();
                    int[] greenShades = {0xFF2E7D32, 0xFF388E3C, 0xFF43A047, 0xFF4CAF50, 0xFF66BB6A, 0xFF81C784, 0xFFA5D6A7};
                    int colorIdx = 0;

                    legendContainer.removeAllViews();
                    for (Map.Entry<String, Integer> entry : typeCounts.entrySet()) {
                        int color = greenShades[colorIdx % greenShades.length];
                        float percent = totalItems > 0 ? (entry.getValue() / (float) totalItems) * 100 : 0;
                        entries.add(new PieChartView.PieEntry(entry.getKey(), entry.getValue(), color));
                        addLegendItem(entry.getKey(), (int)percent, color);
                        colorIdx++;
                    }
                    pieChart.setEntries(entries);
                },
                error -> {
                    if (legendContainer != null) legendContainer.removeAllViews();
                    if (pieChart != null) pieChart.setEntries(new ArrayList<>());
                }
        );
        request.setShouldCache(false); // 🔥 Disable caching
        Volley.newRequestQueue(this).add(request);
    }

    private void addLegendItem(String label, int percent, int color) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 4, 0, 4);

        View dot = new View(this);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(24, 24);
        dotParams.setMargins(0, 0, 16, 0);
        dot.setLayoutParams(dotParams);
        dot.setBackgroundColor(color);

        TextView text = new TextView(this);
        text.setText(label + " (" + percent + "%)");
        text.setTextColor(Color.BLACK);
        text.setTextSize(14f);

        row.addView(dot);
        row.addView(text);
        legendContainer.addView(row);
    }

    private void setStyledCount(TextView textView, String label, String count, int countColor) {
        String fullText = label + ":\n" + count;
        SpannableString spannable = new SpannableString(fullText);
        spannable.setSpan(new StyleSpan(Typeface.BOLD), 0, label.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new ForegroundColorSpan(Color.BLACK), 0, label.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        int start = fullText.indexOf(count);
        spannable.setSpan(new StyleSpan(Typeface.BOLD), start, start + count.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new ForegroundColorSpan(countColor), start, start + count.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(spannable);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
        checkNotificationPermission();
    }
}
