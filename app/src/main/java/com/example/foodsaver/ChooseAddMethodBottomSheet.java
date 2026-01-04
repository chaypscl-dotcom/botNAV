package com.example.foodsaver;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class ChooseAddMethodBottomSheet extends BottomSheetDialogFragment {

    public interface OnMethodSelectedListener {
        void onManualEntry();
        void onBarcodeScanner();
    }

    private OnMethodSelectedListener listener;

    public void setOnMethodSelectedListener(OnMethodSelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.choose_add_method, container, false);

        LinearLayout llBarcode = view.findViewById(R.id.llBarcode);
        LinearLayout llManual = view.findViewById(R.id.llManual);

        llBarcode.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBarcodeScanner();
            }
            dismiss();
        });

        llManual.setOnClickListener(v -> {
            if (listener != null) {
                listener.onManualEntry();
            }
            dismiss();
        });

        return view;
    }
}
