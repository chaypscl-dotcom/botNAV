package com.example.foodsaver;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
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
    TextView tvNoItemsInventory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.inventory);

        SessionManager sessionManager = SessionManager.getInstance(this);
        userId = sessionManager.getUserId();

        if (userId <= 0) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        etSearch = findViewById(R.id.etSearch);
        recyclerView = findViewById(R.id.recyclerInventory);
        tvNoItemsInventory = findViewById(R.id.tvNoItemsInventory);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InventoryAdapter(this, itemList);
        recyclerView.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { adapter.filter(s.toString()); }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        adapter.setOnItemActionListener(new InventoryAdapter.OnItemActionListener() {
            @Override
            public void onEdit(InventoryItem item) {
                AddItemBottomSheet sheet = AddItemBottomSheet.newInstance(item.getId(), item.getName(), item.getType(), item.getExpiry(), item.getImage());
                sheet.setOnItemSavedListener(() -> loadItems());
                sheet.show(getSupportFragmentManager(), "AddItemBottomSheet");
            }
            @Override
            public void onDelete(InventoryItem item) { showDeleteConfirmation(item); }
            @Override
            public void onConsumed(InventoryItem item, int position) { swipeDelete(item, position); }
            @Override
            public void onWaste(InventoryItem item, int position) { swipeDelete(item, position); }
        });

        setupSwipeActions();
        loadItems();

        findViewById(R.id.fab_add).setOnClickListener(v -> {
            AddItemBottomSheet addItemSheet = new AddItemBottomSheet();
            addItemSheet.setOnItemSavedListener(() -> loadItems());
            addItemSheet.show(getSupportFragmentManager(), "AddItemBottomSheet");
        });

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_inventory);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_inventory) return true;
            
            Intent intent = null;
            if (itemId == R.id.nav_home) {
                intent = new Intent(this, HomeActivity.class);
            } else if (itemId == R.id.nav_notification) {
                intent = new Intent(this, NotificationActivity.class);
            } else if (itemId == R.id.nav_profile) {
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
    }

    private void setupSwipeActions() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            private final ColorDrawable background = new ColorDrawable(Color.parseColor("#D32F2F")); // Red for delete
            private final Drawable deleteIcon = ContextCompat.getDrawable(InventoryActivity.this, android.R.drawable.ic_menu_delete);

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) { return false; }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                InventoryItem item = adapter.getItemAt(position);
                
                DeleteConfirmationBottomSheet sheet = new DeleteConfirmationBottomSheet(item.getName(), () -> {
                    swipeDelete(item, position);
                });
                sheet.setCancelListener(() -> {
                    adapter.notifyItemChanged(position);
                });
                sheet.show(getSupportFragmentManager(), "DeleteConfirmationBottomSheet");
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                View itemView = viewHolder.itemView;
                int iconMargin = (itemView.getHeight() - deleteIcon.getIntrinsicHeight()) / 2;
                int iconTop = itemView.getTop() + (itemView.getHeight() - deleteIcon.getIntrinsicHeight()) / 2;
                int iconBottom = iconTop + deleteIcon.getIntrinsicHeight();

                if (dX > 0) { // Right swipe
                    background.setBounds(itemView.getLeft(), itemView.getTop(), itemView.getLeft() + ((int) dX), itemView.getBottom());
                    background.draw(c);
                    int iconLeft = itemView.getLeft() + iconMargin;
                    int iconRight = iconLeft + deleteIcon.getIntrinsicWidth();
                    deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                    deleteIcon.draw(c);
                } else if (dX < 0) { // Left swipe
                    background.setBounds(itemView.getRight() + ((int) dX), itemView.getTop(), itemView.getRight(), itemView.getBottom());
                    background.draw(c);
                    int iconLeft = itemView.getRight() - iconMargin - deleteIcon.getIntrinsicWidth();
                    int iconRight = itemView.getRight() - iconMargin;
                    deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                    deleteIcon.draw(c);
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
    }

    private void swipeDelete(InventoryItem item, int position) {
        String url = ApiConfig.BASE_URL + "delete_items.php";

        adapter.removeItem(position);
        updateNoItemsText();

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(this, "Item deleted permanently", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    loadItems(); 
                    Toast.makeText(this, "Failed to delete from server", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(item.getId()));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    private void showDeleteConfirmation(InventoryItem item) {
        DeleteConfirmationBottomSheet sheet = new DeleteConfirmationBottomSheet(item.getName(), () -> deleteItem(item.getId()));
        sheet.show(getSupportFragmentManager(), "DeleteConfirmationBottomSheet");
    }

    private void loadItems() {
        String url = ApiConfig.BASE_URL + "get_item.php?user_id=" + userId;
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    itemList.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            itemList.add(new InventoryItem(obj.getInt("id"), obj.getString("name"), obj.getString("food_type"), obj.getString("expiry_date"), obj.optString("image_path", "")));
                        }
                        itemList.sort((o1, o2) -> Integer.compare(o1.getDaysLeft(), o2.getDaysLeft()));
                    } catch (Exception e) { e.printStackTrace(); }
                    adapter.updateList(itemList);
                    updateNoItemsText();
                },
                error -> {
                    Toast.makeText(this, "Failed to load items", Toast.LENGTH_SHORT).show();
                    updateNoItemsText();
                }
        );
        Volley.newRequestQueue(this).add(request);
    }

    private void updateNoItemsText() {
        if (tvNoItemsInventory != null) {
            tvNoItemsInventory.setVisibility(itemList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    public void deleteItem(int itemId) {
        String url = ApiConfig.BASE_URL + "delete_items.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> loadItems(),
                error -> Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
        ) {
            @Override protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(itemId));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    @Override protected void onResume() { 
        super.onResume(); 
        loadItems(); 
        BadgeHelper.updateNotificationBadge(this, bottomNavigationView); 
    }

    @Override
    protected void onPause() {
        super.onPause();
        overridePendingTransition(0, 0);
    }
}
