package com.example.foodsaver;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BarcodeScannerBottomSheet extends BottomSheetDialogFragment {

    private EditText etBarcode, itemName, expiryDate;
    private Spinner foodType;
    private ImageView ivPreview;
    private Button btnUpload, btnAdd, btnCancel;
    private PreviewView previewView;
    private TextView tvQuantity;
    private ImageButton btnMinus, btnPlus;
    
    private String encodedImage = ""; 
    private int userId;
    private int quantity = 1;
    private ExecutorService cameraExecutor;
    private BarcodeScanner scanner;
    private boolean isScanning = true;

    public interface OnItemSavedListener {
        void onItemSaved();
    }
    private OnItemSavedListener listener;
    public void setOnItemSavedListener(OnItemSavedListener listener) {
        this.listener = listener;
    }

    private static final String ADD_ITEM_URL = "http://10.0.2.2/api/add_item.php";
    private static final String GET_PRODUCT_URL = "http://10.0.2.2/api/get_product_by_barcode.php?barcode=";
    private static final String OPEN_FOOD_FACTS_URL = "https://world.openfoodfacts.org/api/v0/product/";
    private static final String IMAGE_BASE_URL = "http://10.0.2.2/uploads/";

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startCamera();
                } else {
                    Toast.makeText(requireContext(), "Camera permission is required to scan barcodes", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    encodedImage = encodeImage(uri); 
                    ivPreview.setImageURI(uri);
                    ivPreview.setVisibility(View.VISIBLE);
                }
            });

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
        View view = inflater.inflate(R.layout.barcode_scanner_sheet, container, false);
        initViews(view);
        loadUser();
        setupSpinner();
        setupDatePicker();
        setupQuantityStepper();
        setupButtons();
        setupBarcodeWatcher();
        
        cameraExecutor = Executors.newSingleThreadExecutor();
        scanner = BarcodeScanning.getClient();

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }

        return view;
    }

    private void initViews(View view) {
        etBarcode = view.findViewById(R.id.etBarcode);
        itemName = view.findViewById(R.id.itemName);
        expiryDate = view.findViewById(R.id.expiryDate);
        foodType = view.findViewById(R.id.foodType);
        ivPreview = view.findViewById(R.id.ivPreview);
        btnUpload = view.findViewById(R.id.btnUpload);
        btnAdd = view.findViewById(R.id.btnAdd);
        btnCancel = view.findViewById(R.id.btnCancel);
        previewView = view.findViewById(R.id.previewView);
        tvQuantity = view.findViewById(R.id.tvQuantity);
        btnMinus = view.findViewById(R.id.btnMinus);
        btnPlus = view.findViewById(R.id.btnPlus);
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext());

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(cameraExecutor, image -> {
                    if (!isScanning) {
                        image.close();
                        return;
                    }

                    @androidx.annotation.OptIn(markerClass = androidx.camera.core.ExperimentalGetImage.class)
                    android.media.Image mediaImage = image.getImage();
                    if (mediaImage != null) {
                        InputImage inputImage = InputImage.fromMediaImage(mediaImage, image.getImageInfo().getRotationDegrees());
                        scanner.process(inputImage)
                                .addOnSuccessListener(barcodes -> {
                                    for (Barcode barcode : barcodes) {
                                        String rawValue = barcode.getRawValue();
                                        if (rawValue != null) {
                                            requireActivity().runOnUiThread(() -> {
                                                etBarcode.setText(rawValue);
                                                isScanning = false; // Pause scanning once found
                                            });
                                        }
                                    }
                                })
                                .addOnCompleteListener(task -> image.close());
                    } else {
                        image.close();
                    }
                });

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle((LifecycleOwner) this, cameraSelector, preview, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    private void loadUser() {
        SharedPreferences prefs = requireContext().getSharedPreferences("FoodSaverPrefs", android.content.Context.MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);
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
        expiryDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (view, year, month, day) ->
                    expiryDate.setText(year + "-" + String.format("%02d", (month + 1)) + "-" + String.format("%02d", day)),
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void setupQuantityStepper() {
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
        etBarcode.setOnClickListener(v -> isScanning = true);
    }

    private void setupBarcodeWatcher() {
        etBarcode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() >= 8) fetchProductDetails(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchProductDetails(String barcode) {
        String localUrl = GET_PRODUCT_URL + barcode + "&user_id=" + userId;
        JsonObjectRequest localRequest = new JsonObjectRequest(Request.Method.GET, localUrl, null,
                response -> {
                    try {
                        if (response.has("name") && !response.getString("name").isEmpty()) {
                            itemName.setText(response.getString("name"));
                            if (response.has("food_type")) selectSpinnerType(response.getString("food_type"));
                            if (response.has("image_path") && !response.getString("image_path").isEmpty()) {
                                ivPreview.setVisibility(View.VISIBLE);
                                Glide.with(this).load(IMAGE_BASE_URL + response.getString("image_path")).into(ivPreview);
                            }
                        } else { fetchFromOpenFoodFacts(barcode); }
                    } catch (Exception e) { fetchFromOpenFoodFacts(barcode); }
                },
                error -> fetchFromOpenFoodFacts(barcode)
        );
        Volley.newRequestQueue(requireContext()).add(localRequest);
    }

    private void fetchFromOpenFoodFacts(String barcode) {
        String url = OPEN_FOOD_FACTS_URL + barcode + ".json";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        if (response.getInt("status") == 1) {
                            JSONObject product = response.getJSONObject("product");
                            String name = product.optString("product_name", "");
                            if (name.isEmpty()) name = product.optString("product_name_en", "");
                            if (!name.isEmpty()) {
                                itemName.setText(name);
                                mapCategory(product.optString("categories", "").toLowerCase());
                                String imageUrl = product.optString("image_url", "");
                                if (!imageUrl.isEmpty()) {
                                    ivPreview.setVisibility(View.VISIBLE);
                                    Glide.with(this).load(imageUrl).into(ivPreview);
                                }
                            }
                        }
                    } catch (Exception e) { Log.e("OFF_API", "Error parsing OFF response", e); }
                },
                error -> Log.e("OFF_API", "Error fetching from OFF", error)
        );
        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void mapCategory(String categories) {
        if (categories.contains("dairy") || categories.contains("milk") || categories.contains("cheese")) selectSpinnerType("Dairy");
        else if (categories.contains("meat")) selectSpinnerType("Meat");
        else if (categories.contains("poultry") || categories.contains("chicken")) selectSpinnerType("Poultry");
        else if (categories.contains("seafood") || categories.contains("fish")) selectSpinnerType("Seafood");
        else if (categories.contains("vegetable")) selectSpinnerType("Vegetable");
        else if (categories.contains("fruit")) selectSpinnerType("Fruit");
        else if (categories.contains("grain") || categories.contains("cereal")) selectSpinnerType("Grains");
        else if (categories.contains("bakery") || categories.contains("bread")) selectSpinnerType("Bakery");
        else if (categories.contains("canned")) selectSpinnerType("Canned Goods");
        else if (categories.contains("snack")) selectSpinnerType("Snacks");
        else if (categories.contains("beverage") || categories.contains("drink")) selectSpinnerType("Beverages");
        else if (categories.contains("condiment") || categories.contains("sauce")) selectSpinnerType("Condiments");
        else if (categories.contains("frozen")) selectSpinnerType("Frozen Foods");
    }

    private void selectSpinnerType(String type) {
        ArrayAdapter adapter = (ArrayAdapter) foodType.getAdapter();
        int pos = adapter.getPosition(type);
        if (pos >= 0) foodType.setSelection(pos);
    }

    private String encodeImage(Uri uri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos); 
            byte[] imageBytes = baos.toByteArray();
            return Base64.encodeToString(imageBytes, Base64.DEFAULT);
        } catch (Exception e) { e.printStackTrace(); return ""; }
    }

    private void submitItem() {
        String barcode = etBarcode.getText().toString().trim();
        String name = itemName.getText().toString().trim();
        String type = foodType.getSelectedItem().toString();
        String expiry = expiryDate.getText().toString().trim();

        if (name.isEmpty() || expiry.isEmpty()) {
            Toast.makeText(requireContext(), "Please complete required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(Request.Method.POST, ADD_ITEM_URL,
                response -> {
                    Toast.makeText(requireContext(), "Item(s) added successfully", Toast.LENGTH_LONG).show();
                    if (listener != null) listener.onItemSaved();
                    dismiss();
                },
                error -> Toast.makeText(requireContext(), "Error: " + error.getMessage(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("barcode", barcode);
                params.put("name", name);
                params.put("type", type);
                params.put("expiry", expiry);
                params.put("image", encodedImage); 
                params.put("quantity", String.valueOf(quantity)); 
                return params;
            }
        };

        Volley.newRequestQueue(requireContext()).add(request);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) cameraExecutor.shutdown();
    }
}
