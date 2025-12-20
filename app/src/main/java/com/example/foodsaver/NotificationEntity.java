package com.example.foodsaver;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifications")
public class NotificationEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String message;
    public long timestamp;
    public int daysLeft; // 🔥 NEW

    public NotificationEntity(String title, String message, long timestamp, int daysLeft) {
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.daysLeft = daysLeft;
    }
}


