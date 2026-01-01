package com.example.foodsaver;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class DeleteConfirmationBottomSheet extends BottomSheetDialogFragment {

    private final String itemName;
    private final OnDeleteConfirmedListener listener;

    public interface OnDeleteConfirmedListener {
        void onDeleteConfirmed();
    }

    public DeleteConfirmationBottomSheet(String itemName, OnDeleteConfirmedListener listener) {
        this.itemName = itemName;
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.delete_confirmation_sheet, container, false);

        TextView tvMessage = view.findViewById(R.id.tvDeleteMessage);
        Button btnCancel = view.findViewById(R.id.btnCancel);
        Button btnDelete = view.findViewById(R.id.btnConfirmDelete);

        tvMessage.setText("Are you sure you want to delete \"" + itemName + "\"?");

        btnCancel.setOnClickListener(v -> dismiss());
        
        btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteConfirmed();
            }
            dismiss();
        });

        return view;
    }
}
