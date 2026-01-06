package com.example.foodsaver;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter
        extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    List<NotificationEntity> list;

    public NotificationAdapter(List<NotificationEntity> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationEntity n = list.get(position);

        holder.tvTitle.setText(n.title);
        holder.tvMessage.setText(n.message);

        String time = new SimpleDateFormat(
                "MMM dd, hh:mm a",
                Locale.getDefault()
        ).format(new Date(n.timestamp));

        holder.tvTime.setText(time);

        if ("Smart Daily Food Digest".equalsIgnoreCase(n.title)) {
            holder.tvBadge.setText("Smart Suggestion");
            holder.tvBadge.setBackgroundResource(R.drawable.bg_days_green);
        } else if (n.daysLeft <= 0) {
            holder.tvBadge.setText("EXPIRED");
            holder.tvBadge.setBackgroundResource(R.drawable.badge_red);
        } else if (n.daysLeft == 1) {
            holder.tvBadge.setText("1 DAY LEFT");
            holder.tvBadge.setBackgroundResource(R.drawable.badge_orange);
        } else {
            holder.tvBadge.setText("EXPIRING");
            holder.tvBadge.setBackgroundResource(R.drawable.badge_yellow);
        }

        // 🔥 Deep link to inventory when clicking the notification in the list
        holder.itemView.setOnClickListener(v -> {
            // Extract the item name from the message (assumes message starts with the item name)
            // Or better, we can improve the logic to store the item name specifically.
            // For now, we'll try to parse it or use the message structure.
            String message = n.message;
            String itemName = message.split(" ")[0]; // Very basic parsing

            Intent intent = new Intent(v.getContext(), InventoryActivity.class);
            intent.putExtra("search_query", itemName);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMessage, tvTime, tvBadge;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTime = itemView.findViewById(R.id.tvNotifTime);
            tvBadge = itemView.findViewById(R.id.tvBadge);
        }
    }
}
