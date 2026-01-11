package com.example.foodsaver;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifications")
public class NotificationEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;
    public String title;
    public String message;
    public long timestamp;
    public int daysLeft;
    public String type; // "EXPIRATION" or "SMART_DIGEST"
    public boolean isRead;
    public boolean isCleared;

    public NotificationEntity(int userId, String title, String message, long timestamp, int daysLeft, String type) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.daysLeft = daysLeft;
        this.type = type;
        this.isRead = false;
        this.isCleared = false;
    }
}
