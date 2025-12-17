package com.example.foodsaver;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

    Context context;
    List<InventoryItem> list;

    // 🔥 Listener for EDIT & DELETE
    public interface OnItemActionListener {
        void onEdit(InventoryItem item);
        void onDelete(InventoryItem item);
    }

    private OnItemActionListener listener;

    // Setter for listener
    public void setOnItemActionListener(OnItemActionListener l) {
        this.listener = l;
    }

    public InventoryAdapter(Context context, List<InventoryItem> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_inventory, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        InventoryItem item = list.get(position);

        h.name.setText(item.getName());
        h.type.setText("Type: " + item.getType());
        h.expiry.setText("Expiry: " + item.getExpiry());

        // EDIT button → send event to InventoryActivity
        h.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(item);
        });

        // DELETE button → send event to InventoryActivity
        h.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(item);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, type, expiry;
        Button btnEdit, btnDelete;

        ViewHolder(View v) {
            super(v);
            name = v.findViewById(R.id.tvName);
            type = v.findViewById(R.id.tvType);
            expiry = v.findViewById(R.id.tvExpiry);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
