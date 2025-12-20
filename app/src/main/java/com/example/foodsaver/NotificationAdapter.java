package com.example.foodsaver;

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

        if (n.daysLeft <= 0) {
            holder.tvBadge.setText("EXPIRED");
            holder.tvBadge.setBackgroundResource(R.drawable.badge_red);
        } else if (n.daysLeft == 1) {
            holder.tvBadge.setText("1 DAY LEFT");
            holder.tvBadge.setBackgroundResource(R.drawable.badge_orange);
        } else {
            holder.tvBadge.setText("EXPIRING");
            holder.tvBadge.setBackgroundResource(R.drawable.badge_yellow);
        }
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
