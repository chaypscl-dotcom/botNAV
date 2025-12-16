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

    public interface OnItemActionListener {
        void onEdit(InventoryItem item);
        void onDelete(InventoryItem item);
    }

    OnItemActionListener listener;

    public void setOnItemActionListener(OnItemActionListener l) {
        listener = l;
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
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        InventoryItem item = list.get(pos);

        h.name.setText(item.getName());
        h.type.setText("Type: " + item.getType());
        h.expiry.setText("Expiry: " + item.getExpiry());

        h.btnEdit.setOnClickListener(v -> listener.onEdit(item));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(item));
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
