package com.example.foodsaver;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.concurrent.Executors;

public class LogoutConfirmationBottomSheet extends BottomSheetDialogFragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.logout_confirmation_sheet, container, false);

        Button btnCancel = view.findViewById(R.id.btnCancelLogout);
        Button btnLogout = view.findViewById(R.id.btnConfirmLogout);

        btnCancel.setOnClickListener(v -> dismiss());

        btnLogout.setOnClickListener(v -> {
            int userId = SessionManager.getInstance(requireContext()).getUserId();
            
            // 🔥 Clear notifications for this user specifically on logout
            Executors.newSingleThreadExecutor().execute(() -> {
                if (userId != -1) {
                    NotificationDatabase.getInstance(requireContext()).notificationDao().deleteAll(userId);
                }
                
                requireActivity().runOnUiThread(() -> {
                    SessionManager.getInstance(requireContext()).logout();
                    Intent intent = new Intent(requireContext(), MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    dismiss();
                });
            });
        });

        return view;
    }
}
