package com.example.foodsaver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class NotificationWorker extends Worker {

    private static final String CHANNEL_ID = "expiry_channel";

    public NotificationWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        createChannel();

        int currentUserId = SessionManager.getInstance(getApplicationContext()).getUserId();
        if (currentUserId == -1) return Result.success();

        try {
            URL url = new URL("http://foodsaver.atwebpages.com/get_expiring_notifications.php?user_id=" + currentUserId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) json.append(line);

            JSONArray array = new JSONArray(json.toString());
            
            NotificationDatabase db = NotificationDatabase.getInstance(getApplicationContext());

            List<String> expiringSoonItems = new ArrayList<>();
            List<String> expiredItems = new ArrayList<>();

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String itemName = obj.optString("name", "An item");
                int daysLeft = obj.getInt("days_left");

                String individualTitle = "";
                String individualMessage = "";

                if (daysLeft < 0) {
                    expiredItems.add(itemName);
                    individualTitle = "❌ Item Expired";
                    individualMessage = itemName + " has already expired!";
                } else if (daysLeft == 0) {
                    expiringSoonItems.add(itemName);
                    individualTitle = "⏰ Expires Today";
                    individualMessage = itemName + " expires today!";
                } else if (daysLeft <= 3) {
                    expiringSoonItems.add(itemName);
                    individualTitle = "⚠️ Expiring Soon";
                    individualMessage = itemName + " expires in " + daysLeft + " days";
                }

                if (!individualTitle.isEmpty()) {
                    // Check if this specific notification was EVER sent (even if cleared)
                    int count = db.notificationDao().checkEverExists(currentUserId, individualTitle, individualMessage);
                    if (count == 0) {
                        showIndividualNotification(individualTitle, individualMessage, itemName);
                        db.notificationDao().insert(new NotificationEntity(currentUserId, individualTitle, individualMessage, System.currentTimeMillis(), daysLeft, "EXPIRATION"));
                    }
                }
            }

            if (!expiringSoonItems.isEmpty() || !expiredItems.isEmpty()) {
                String smartTitle = "Smart Daily Food Digest 🍏";
                StringBuilder smartMessage = new StringBuilder();

                if (!expiredItems.isEmpty()) {
                    smartMessage.append(expiredItems.size()).append(" items have expired. ");
                }
                if (!expiringSoonItems.isEmpty()) {
                    smartMessage.append(expiringSoonItems.size()).append(" items expiring soon! ");
                    String suggestion = getMealSuggestion(expiringSoonItems);
                    smartMessage.append("Try making a ").append(suggestion).append(" today.");
                }

                String finalSmartMsg = smartMessage.toString();
                // Check if this smart digest was EVER sent
                int smartCount = db.notificationDao().checkEverExists(currentUserId, smartTitle, finalSmartMsg);
                if (smartCount == 0) {
                    showSmartNotification(smartTitle, finalSmartMsg);
                    db.notificationDao().insert(new NotificationEntity(currentUserId, smartTitle, finalSmartMsg, System.currentTimeMillis(), 0, "SMART_DIGEST"));
                }
            }

            return Result.success();

        } catch (Exception e) {
            Log.e("NotificationWorker", "Error in doWork", e);
            return Result.failure();
        }
    }

    private String getMealSuggestion(List<String> items) {
        String itemsStr = items.toString().toLowerCase();
        if (itemsStr.contains("milk") || itemsStr.contains("egg")) return "Frittata or Omelet";
        if (itemsStr.contains("bread") || itemsStr.contains("cheese")) return "Grilled Cheese Sandwich";
        if (itemsStr.contains("tomato") || itemsStr.contains("pasta")) return "Pasta Marinara";
        if (itemsStr.contains("chicken") || itemsStr.contains("beef")) return "Stir-fry";
        if (itemsStr.contains("apple") || itemsStr.contains("banana")) return "Fruit Smoothie";
        return "Healthy Mixed Salad";
    }

    private void showIndividualNotification(String title, String message, String itemName) {
        Context context = getApplicationContext();
        Intent intent = new Intent(context, InventoryActivity.class);
        intent.putExtra("search_query", itemName);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP); // Single Top to handle onNewIntent
        
        PendingIntent pendingIntent = PendingIntent.getActivity(context, (int) System.currentTimeMillis(), intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        manager.notify((int) title.hashCode() + (int) System.currentTimeMillis(), builder.build());
    }

    private void showSmartNotification(String title, String message) {
        Context context = getApplicationContext();
        // Smart notifications go to HOME instead of Inventory
        Intent intent = new Intent(context, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 1001, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        manager.notify(1001, builder.build());
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Smart Food Alerts", NotificationManager.IMPORTANCE_HIGH);
            NotificationManager manager = getApplicationContext().getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }
}
