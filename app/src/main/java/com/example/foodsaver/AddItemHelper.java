package com.example.foodsaver;

import androidx.appcompat.app.AppCompatActivity;

public class AddItemHelper {

    public static void openAddItem(AppCompatActivity activity) {
        // Since we unified the sheets, we now just open AddItemBottomSheet directly.
        // This sheet now contains both manual entry and the barcode scanner.
        AddItemBottomSheet sheet = new AddItemBottomSheet();
        sheet.show(activity.getSupportFragmentManager(), "AddItemBottomSheet");
    }
}
