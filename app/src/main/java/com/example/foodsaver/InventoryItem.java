package com.example.foodsaver;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class InventoryItem {

    private int id;
    private String name, type, expiry, image;

    public InventoryItem(int id, String name, String type, String expiry, String image) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.expiry = expiry;
        this.image = image;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getExpiry() { return expiry; }
    public String getImage() { return image; }

    // ✅ CALCULATE DAYS LEFT FROM CALENDAR
    public int getDaysLeft() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date expiryDate = sdf.parse(expiry);
            Date today = new Date();

            long diff = expiryDate.getTime() - today.getTime();
            return (int) TimeUnit.MILLISECONDS.toDays(diff);
        } catch (Exception e) {
            return 0;
        }
    }

}
