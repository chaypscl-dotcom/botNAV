package com.example.foodsaver;

import android.app.Activity;
import android.graphics.Color;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.concurrent.Executors;

public class BadgeHelper {

    public static void updateNotificationBadge(Activity activity, BottomNavigationView bottomNavigationView) {
        if (bottomNavigationView == null) return;

        // 🔥 Get current user ID to fetch only their unread count
        int userId = SessionManager.getInstance(activity).getUserId();
        if (userId == -1) return;

        Executors.newSingleThreadExecutor().execute(() -> {
            int unreadCount = NotificationDatabase.getInstance(activity).notificationDao().getUnreadCount(userId);
            activity.runOnUiThread(() -> {
                BadgeDrawable badge = bottomNavigationView.getOrCreateBadge(R.id.nav_notification);
                if (unreadCount > 0) {
                    badge.setVisible(true);
                    badge.setNumber(unreadCount);
                    badge.setBackgroundColor(Color.RED);
                    badge.setBadgeTextColor(Color.WHITE);
                } else {
                    badge.setVisible(false);
                }
            });
        });
    }
}
