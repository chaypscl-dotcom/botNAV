package com.example.foodsaver;

import androidx.appcompat.app.AppCompatActivity;

public class AddItemHelper {

    public static void openAddItem(AppCompatActivity activity) {
        new AddItemBottomSheet()
                .show(activity.getSupportFragmentManager(), "AddItemBottomSheet");
    }
}
