package com.example.foodsaver;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class ClearNotifBottomSheet extends BottomSheetDialogFragment {

    private final Runnable onClear;

    public ClearNotifBottomSheet(Runnable onClear) {
        this.onClear = onClear;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.clear_notif_confirmation_sheet, container, false);

        Button btnCancel = view.findViewById(R.id.btnCancelClear);
        Button btnClear = view.findViewById(R.id.btnConfirmClear);

        btnCancel.setOnClickListener(v -> dismiss());
        btnClear.setOnClickListener(v -> {
            if (onClear != null) onClear.run();
            dismiss();
        });

        return view;
    }
}
