package com.example.foodsaver;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifications")
public class NotificationEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId; // 🔥 Added to separate data by account
    public String title;
    public String message;
    public long timestamp;
    public int daysLeft;
    public boolean isRead;
    public boolean isCleared;

    public NotificationEntity(int userId, String title, String message, long timestamp, int daysLeft) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.daysLeft = daysLeft;
        this.isRead = false;
        this.isCleared = false;
    }
}
