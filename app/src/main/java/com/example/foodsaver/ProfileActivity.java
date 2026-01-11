package com.example.foodsaver;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ProfileActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;
    TextView tvUserName, tvUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile);

        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_profile) return true;

            Intent intent = null;
            if (itemId == R.id.nav_home) {
                intent = new Intent(this, HomeActivity.class);
            } else if (itemId == R.id.nav_inventory) {
                intent = new Intent(this, InventoryActivity.class);
            } else if (itemId == R.id.nav_notification) {
                intent = new Intent(this, NotificationActivity.class);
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
        fab.setOnClickListener(v ->
                AddItemHelper.openAddItem(this)
        );

        setupClickListeners();
        loadProfileData();
    }

    private void loadProfileData() {
        SharedPreferences prefs = getSharedPreferences("FoodSaverPrefs", MODE_PRIVATE);
        String name = prefs.getString("name", "User Name");
        String email = prefs.getString("email", "user@example.com");

        tvUserName.setText(name);
        tvUserEmail.setText(email);
    }

    private void setupClickListeners() {
        LinearLayout editProfile = findViewById(R.id.option_edit_profile);
        LinearLayout changePassword = findViewById(R.id.option_change_password);
        LinearLayout about = findViewById(R.id.option_about);
        LinearLayout logout = findViewById(R.id.option_logout);

        editProfile.setOnClickListener(v -> {
            new EditProfileBottomSheet().show(getSupportFragmentManager(), "EditProfileBottomSheet");
        });

        changePassword.setOnClickListener(v -> {
            new ChangePasswordBottomSheet().show(getSupportFragmentManager(), "ChangePasswordBottomSheet");
        });

        about.setOnClickListener(v -> {
            new AboutBottomSheet().show(getSupportFragmentManager(), "AboutBottomSheet");
        });

        logout.setOnClickListener(v -> showLogoutConfirmation());
    }

    private void showLogoutConfirmation() {
        new LogoutConfirmationBottomSheet().show(getSupportFragmentManager(), "LogoutConfirmationBottomSheet");
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData(); // Refresh data when returning to the activity
        BadgeHelper.updateNotificationBadge(this, bottomNavigationView);
    }
}
