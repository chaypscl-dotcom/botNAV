package com.example.foodsaver;

import androidx.appcompat.app.AppCompatActivity;

public class AddItemHelper {

    public static void openAddItem(AppCompatActivity activity) {
        ChooseAddMethodBottomSheet chooseSheet = new ChooseAddMethodBottomSheet();
        chooseSheet.setOnMethodSelectedListener(new ChooseAddMethodBottomSheet.OnMethodSelectedListener() {
            @Override
            public void onManualEntry() {
                AddItemBottomSheet sheet = new AddItemBottomSheet();
                // Note: Activities using this helper (Profile, Notifications) 
                // might need to refresh data, but they usually do so in onResume().
                sheet.show(activity.getSupportFragmentManager(), "AddItemBottomSheet");
            }

            @Override
            public void onBarcodeScanner() {
                BarcodeScannerBottomSheet sheet = new BarcodeScannerBottomSheet();
                sheet.show(activity.getSupportFragmentManager(), "BarcodeScannerBottomSheet");
            }
        });
        chooseSheet.show(activity.getSupportFragmentManager(), "ChooseAddMethodBottomSheet");
    }
}
