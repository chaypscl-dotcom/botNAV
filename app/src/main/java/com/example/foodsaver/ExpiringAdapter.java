package com.example.foodsaver;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class ExpiringAdapter extends RecyclerView.Adapter<ExpiringAdapter.ViewHolder> {

    private List<ItemEntity> items = new ArrayList<>();

    // Call this after fetching data from PHP
    public void setItems(List<ItemEntity> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expiring, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ItemEntity item = items.get(position);

        holder.tvItemName.setText(item.getName());

        long daysLeft = calculateDaysLeft(item.getExpiryDate());

        if (daysLeft <= 0) {
            holder.tvBadge.setText("🚨");
            holder.tvDaysLeft.setText("EXPIRED");
            holder.tvDaysLeft.setBackgroundResource(R.drawable.bg_days_red);

        } else if (daysLeft <= 3) {
            holder.tvBadge.setText("⚠️");
            holder.tvDaysLeft.setText(daysLeft + " day" + (daysLeft > 1 ? "s" : "") + " left");
            holder.tvDaysLeft.setBackgroundResource(R.drawable.bg_days_yellow);

        } else {
            holder.tvBadge.setText("✅");
            holder.tvDaysLeft.setText(daysLeft + " days left");
            holder.tvDaysLeft.setBackgroundResource(R.drawable.bg_days_green);
        }
    }


    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemName, tvDaysLeft, tvBadge;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvDaysLeft = itemView.findViewById(R.id.tvDaysLeft);
            tvBadge = itemView.findViewById(R.id.tvBadge);
        }
    }

    private long calculateDaysLeft(String expiryDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            // Normalize TODAY to midnight
            Date today = sdf.parse(sdf.format(new Date()));
            Date expiry = sdf.parse(expiryDate);

            long diff = expiry.getTime() - today.getTime();
            return TimeUnit.MILLISECONDS.toDays(diff);

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}
