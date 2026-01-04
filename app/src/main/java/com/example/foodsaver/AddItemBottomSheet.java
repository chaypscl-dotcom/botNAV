package com.example.foodsaver;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AddItemBottomSheet extends BottomSheetDialogFragment {

    private EditText itemName, expiryDate;
    private Spinner foodType;
    private ImageView ivPreview;
    private Button btnUpload, btnAdd, btnCancel;
    private TextView textView44, tvQuantity;
    private ImageButton btnMinus, btnPlus;
    private View llQuantity;

    private String encodedImage = ""; 
    private int userId;
    private boolean isEdit = false;
    private int itemId = -1;
    private int quantity = 1;

    public interface OnItemSavedListener {
        void onItemSaved();
    }
    private OnItemSavedListener listener;
    public void setOnItemSavedListener(OnItemSavedListener listener) {
        this.listener = listener;
    }

    private static final String ADD_ITEM_URL = "http://10.0.2.2/api/add_item.php";
    private static final String UPDATE_ITEM_URL = "http://10.0.2.2/api/update_item.php";
    private static final String IMAGE_BASE_URL = "http://10.0.2.2/uploads/";

    private static final String ARG_ID = "id";
    private static final String ARG_NAME = "name";
    private static final String ARG_TYPE = "type";
    private static final String ARG_EXPIRY = "expiry";
    private static final String ARG_IMAGE = "image";

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    encodedImage = encodeImage(uri); 
                    ivPreview.setImageURI(uri);
                    ivPreview.setVisibility(View.VISIBLE);
                }
            });

    public static AddItemBottomSheet newInstance(int id, String name, String type, String expiry, String image) {
        AddItemBottomSheet sheet = new AddItemBottomSheet();
        Bundle args = new Bundle();
        args.putInt(ARG_ID, id);
        args.putString(ARG_NAME, name);
        args.putString(ARG_TYPE, type);
        args.putString(ARG_EXPIRY, expiry);
        args.putString(ARG_IMAGE, image);
        sheet.setArguments(args);
        return sheet;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog d = (BottomSheetDialog) dialogInterface;
            View bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
            }
        });
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.add_item, container, false);
        initViews(view);
        loadUser();
        setupSpinner();
        setupDatePicker();
        setupQuantityStepper();
        setupButtons();
        handleEditMode();
        return view;
    }

    private void initViews(View view) {
        itemName = view.findViewById(R.id.itemName);
        expiryDate = view.findViewById(R.id.expiryDate);
        foodType = view.findViewById(R.id.foodType);
        ivPreview = view.findViewById(R.id.ivPreview);
        btnUpload = view.findViewById(R.id.btnUpload);
        btnAdd = view.findViewById(R.id.btnAdd);
        btnCancel = view.findViewById(R.id.btnCancel);
        textView44 = view.findViewById(R.id.textView44);
        tvQuantity = view.findViewById(R.id.tvQuantity);
        btnMinus = view.findViewById(R.id.btnMinus);
        btnPlus = view.findViewById(R.id.btnPlus);
        llQuantity = view.findViewById(R.id.llQuantity);
    }

    private void loadUser() {
        SharedPreferences prefs = requireContext().getSharedPreferences("FoodSaverPrefs", android.content.Context.MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);
    }

    private void handleEditMode() {
        if (getArguments() == null || getArguments().getInt(ARG_ID) == -1) return;
        isEdit = true;
        itemId = getArguments().getInt(ARG_ID);
        itemName.setText(getArguments().getString(ARG_NAME));
        expiryDate.setText(getArguments().getString(ARG_EXPIRY));
        
        String type = getArguments().getString(ARG_TYPE);
        if (type != null) {
            ArrayAdapter adapter = (ArrayAdapter) foodType.getAdapter();
            foodType.setSelection(adapter.getPosition(type));
        }

        String imageName = getArguments().getString(ARG_IMAGE);
        if (imageName != null && !imageName.isEmpty()) {
            ivPreview.setVisibility(View.VISIBLE);
            Glide.with(this)
                    .load(IMAGE_BASE_URL + imageName)
                    .placeholder(R.drawable.ic_placeholder)
                    .into(ivPreview);
        }
        
        textView44.setText("Update Item");
        btnAdd.setText("Update Item");
        if (llQuantity != null) llQuantity.setVisibility(View.GONE); 
    }

    private void setupSpinner() {
        String[] foodTypes = {
                "Dairy", "Meat", "Poultry", "Seafood", "Vegetable", 
                "Fruit", "Grains", "Bakery", "Canned Goods", 
                "Snacks", "Beverages", "Condiments", "Frozen Foods", "Others"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, foodTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        foodType.setAdapter(adapter);
    }

    private void setupDatePicker() {
        expiryDate.setFocusable(false);
        expiryDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (view, year, month, day) ->
                    expiryDate.setText(year + "-" + String.format("%02d", (month + 1)) + "-" + String.format("%02d", day)),
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void setupQuantityStepper() {
        if (btnMinus == null || btnPlus == null || tvQuantity == null) return;
        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
            }
        });
        btnPlus.setOnClickListener(v -> {
            quantity++;
            tvQuantity.setText(String.valueOf(quantity));
        });
    }

    private void setupButtons() {
        btnUpload.setOnClickListener(v -> imagePicker.launch("image/*"));
        btnAdd.setOnClickListener(v -> submitItem());
        btnCancel.setOnClickListener(v -> dismiss());
    }

    private String encodeImage(Uri uri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos); 
            byte[] imageBytes = baos.toByteArray();
            return Base64.encodeToString(imageBytes, Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private void submitItem() {
        String name = itemName.getText().toString().trim();
        String type = foodType.getSelectedItem().toString();
        String expiry = expiryDate.getText().toString().trim();

        if (name.isEmpty() || expiry.isEmpty()) {
            Toast.makeText(requireContext(), "Please complete required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = isEdit ? UPDATE_ITEM_URL : ADD_ITEM_URL;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(requireContext(), isEdit ? "Item updated" : "Item added", Toast.LENGTH_LONG).show();
                    if (listener != null) listener.onItemSaved(); 
                    dismiss();
                },
                error -> Toast.makeText(requireContext(), "Error: " + error.getMessage(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("name", name);
                params.put("type", type);
                params.put("expiry", expiry);
                params.put("image", encodedImage); 
                if (!isEdit) {
                    params.put("quantity", String.valueOf(quantity)); 
                }

                if (isEdit) {
                    params.put("item_id", String.valueOf(itemId)); 
                }
                return params;
            }
        };

        Volley.newRequestQueue(requireContext()).add(request);
    }
}
