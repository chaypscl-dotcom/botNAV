package com.example.foodsaver;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface NotificationDao {

    @Insert
    void insert(NotificationEntity notification);

    @Query("SELECT * FROM notifications WHERE userId = :userId AND isCleared = 0 ORDER BY timestamp DESC")
    List<NotificationEntity> getAllNotifications(int userId);

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND isRead = 0 AND isCleared = 0")
    int getUnreadCount(int userId);

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId AND isRead = 0 AND isCleared = 0")
    void markAllAsRead(int userId);

    @Query("UPDATE notifications SET isCleared = 1 WHERE userId = :userId")
    void markAllAsCleared(int userId);

    @Query("DELETE FROM notifications WHERE userId = :userId")
    void deleteAll(int userId);

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND title = :title AND message = :message AND timestamp >= :startOfDay AND timestamp <= :endOfDay")
    int checkExists(int userId, String title, String message, long startOfDay, long endOfDay);

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND title = :title AND message = :message")
    int checkEverExists(int userId, String title, String message);
}
