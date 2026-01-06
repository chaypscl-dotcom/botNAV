package com.example.foodsaver;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

    Context context;
    List<InventoryItem> originalList;
    List<InventoryItem> filteredList;

    private static final String IMAGE_BASE_URL = "http://foodsaver.atwebpages.com/uploads/";

    public interface OnItemActionListener {
        void onEdit(InventoryItem item);
        void onDelete(InventoryItem item);
        void onConsumed(InventoryItem item, int position);
        void onWaste(InventoryItem item, int position);
    }

    private OnItemActionListener listener;

    public void setOnItemActionListener(OnItemActionListener l) {
        this.listener = l;
    }

    public InventoryAdapter(Context context, List<InventoryItem> list) {
        this.context = context;
        this.originalList = list;
        this.filteredList = new ArrayList<>(list);
    }

    public void updateList(List<InventoryItem> newList) {
        this.originalList = newList;
        this.filteredList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public InventoryItem getItemAt(int position) {
        return filteredList.get(position);
    }

    public void removeItem(int position) {
        InventoryItem item = filteredList.get(position);
        originalList.remove(item);
        filteredList.remove(position);
        notifyItemRemoved(position);
    }

    public void filter(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(originalList);
        } else {
            String filterPattern = query.toLowerCase().trim();
            for (InventoryItem item : originalList) {
                if (item.getName().toLowerCase().contains(filterPattern) ||
                    item.getType().toLowerCase().contains(filterPattern)) {
                    filteredList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_inventory, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        InventoryItem item = filteredList.get(position);

        h.name.setText(item.getName());
        h.type.setText("Type: " + item.getType());
        h.expiry.setText("Expiry: " + item.getExpiry());

        // 🏷️ Badge Logic
        int days = item.getDaysLeft();
        if (days < 0) {
            h.badge.setText("Expired");
            h.badge.setBackgroundResource(R.drawable.badge_red);
        } else if (days == 0) {
            h.badge.setText("Expires Today");
            h.badge.setBackgroundResource(R.drawable.badge_orange);
        } else if (days <= 3) {
            h.badge.setText(days + " Days Left");
            h.badge.setBackgroundResource(R.drawable.badge_orange);
        } else if (days <= 7) {
            h.badge.setText(days + " Days Left");
            h.badge.setBackgroundResource(R.drawable.badge_yellow);
        } else {
            h.badge.setText(days + " Days Left");
            h.badge.setBackgroundResource(R.drawable.bg_days_green);
        }

        // 🖼️ SMART IMAGE LOADING
        String imagePath = item.getImage();
        if (imagePath != null && !imagePath.isEmpty()) {
            String finalUrl;
            // If the path starts with http, it's an external Open Food Facts image
            if (imagePath.startsWith("http")) {
                finalUrl = imagePath;
            } else {
                // Otherwise, it's a local upload from your server
                finalUrl = IMAGE_BASE_URL + imagePath;
            }

            Glide.with(context)
                    .load(finalUrl)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_placeholder)
                    .into(h.image);
        } else {
            h.image.setImageResource(R.drawable.ic_placeholder);
        }

        h.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(item);
        });

        h.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(item);
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, type, expiry, badge;
        ImageView image;
        Button btnEdit, btnDelete;

        ViewHolder(View v) {
            super(v);
            name = v.findViewById(R.id.tvName);
            type = v.findViewById(R.id.tvType);
            expiry = v.findViewById(R.id.tvExpiry);
            badge = v.findViewById(R.id.tvDaysLeftBadge);
            image = v.findViewById(R.id.ivItemImage);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
