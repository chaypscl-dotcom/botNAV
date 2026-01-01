package com.example.foodsaver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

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
import java.util.Calendar;

public class NotificationWorker extends Worker {

    private static final String CHANNEL_ID = "expiry_channel";

    public NotificationWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        createChannel();

        // 🔥 Get current user ID to store notifications correctly
        int currentUserId = SessionManager.getInstance(getApplicationContext()).getUserId();
        if (currentUserId == -1) return Result.success(); // No user logged in

        try {
            // Note: Ideally the API should also take user_id, but if it returns all, 
            // we at least tag them to the current user locally.
            URL url = new URL("http://10.0.2.2/api/get_expiring_notifications.php?user_id=" + currentUserId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }

            JSONArray array = new JSONArray(json.toString());
            NotificationDatabase db =
                    NotificationDatabase.getInstance(getApplicationContext());

            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            long startOfDay = cal.getTimeInMillis();

            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            long endOfDay = cal.getTimeInMillis();

            for (int i = 0; i < array.length(); i++) {

                JSONObject obj = array.getJSONObject(i);
                String itemName = obj.optString("name", "An item"); 
                int daysLeft = obj.getInt("days_left");

                String title;
                String message;

                if (daysLeft < 0) {
                    title = "❌ Item Expired";
                    message = itemName + " has already expired!";
                } else if (daysLeft == 0) {
                    title = "⏰ Expires Today";
                    message = itemName + " expires today!";
                } else if (daysLeft <= 5) {
                    title = "⚠️ Expiring Soon";
                    message = itemName + " expires in " + daysLeft + " days";
                } else {
                    continue;
                }

                // 🔥 Check exists per user
                int count = db.notificationDao().checkExists(currentUserId, title, message, startOfDay, endOfDay);
                
                if (count == 0) {
                    showNotification(title, message, itemName);

                    db.notificationDao().insert(
                            new NotificationEntity(
                                    currentUserId, // 🔥 Store user ID
                                    title,
                                    message,
                                    System.currentTimeMillis(),
                                    daysLeft
                            )
                    );
                }
            }

            return Result.success();

        } catch (Exception e) {
            e.printStackTrace();
            return Result.failure();
        }
    }

    private void showNotification(String title, String message, String itemName) {
        Context context = getApplicationContext();
        
        Intent intent = new Intent(context, InventoryActivity.class);
        intent.putExtra("search_query", itemName);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 
                (int) System.currentTimeMillis(), 
                intent, 
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        manager.notify((int) title.hashCode() + (int) System.currentTimeMillis(), builder.build());
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Expiry Alerts",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            NotificationManager manager =
                    getApplicationContext()
                            .getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }
}
