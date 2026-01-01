package com.example.foodsaver;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ProfileActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    Intent intent = new Intent(ProfileActivity.this, HomeActivity.class);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_inventory) {
                    Intent intent = new Intent(ProfileActivity.this, InventoryActivity.class);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_notification) {
                    Intent intent = new Intent(ProfileActivity.this, NotificationActivity.class);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    // Already on profile screen
                    return true;
                }
                return false;
            }
        });

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v ->
                AddItemHelper.openAddItem(this)
        );

        setupClickListeners();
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
        BadgeHelper.updateNotificationBadge(this, bottomNavigationView);
    }
}
