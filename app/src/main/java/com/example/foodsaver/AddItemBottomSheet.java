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

import com.android.volley.DefaultRetryPolicy;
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

public class AddItemBottomSheet extends BottomSheetDialogFragment {

    private EditText etBarcode, itemName, expiryDate;
    private AutoCompleteTextView foodType;
    private ImageView ivPreview;
    private Button btnUpload, btnAdd, btnCancel;
    private PreviewView previewView;
    private TextView textView44;
    private View cvScanner;
    private ProgressBar pbBarcodeLoading;

    private String encodedImage = ""; 
    private String externalImageUrl = ""; 
    private int userId;
    private boolean isEdit = false;
    private int itemId = -1;
    private boolean isImageProcessing = false;
    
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

    private static final String ADD_ITEM_URL = ApiConfig.BASE_URL + "add_item.php";
    private static final String UPDATE_ITEM_URL = ApiConfig.BASE_URL + "update_item.php";
    private static final String GET_PRODUCT_URL = ApiConfig.BASE_URL + "get_product_by_barcode.php?barcode=";
    private static final String OPEN_FOOD_FACTS_URL = "https://world.openfoodfacts.org/api/v0/product/";
    private static final String IMAGE_BASE_URL = ApiConfig.BASE_URL + "uploads/";

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) startCamera();
            });

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    externalImageUrl = ""; 
                    Glide.with(this).load(uri).into(ivPreview);
                    processImage(uri);
                }
            });

    public static AddItemBottomSheet newInstance(int id, String name, String type, String expiry, String image) {
        AddItemBottomSheet sheet = new AddItemBottomSheet();
        Bundle args = new Bundle();
        args.putInt("id", id);
        args.putString("name", name);
        args.putString("type", type);
        args.putString("expiry", expiry);
        args.putString("image", image);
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
        setupButtons();
        setupBarcodeWatcher();
        handleEditMode();

        cameraExecutor = Executors.newSingleThreadExecutor();
        scanner = BarcodeScanning.getClient();

        if (!isEdit) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        } else {
            cvScanner.setVisibility(View.GONE);
            View tilBarcode = view.findViewById(R.id.tilBarcode);
            if (tilBarcode != null) tilBarcode.setVisibility(View.GONE);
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
        textView44 = view.findViewById(R.id.textView44);
        cvScanner = view.findViewById(R.id.cvScanner);
        pbBarcodeLoading = view.findViewById(R.id.pbBarcodeLoading);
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
                    if (!isScanning) { image.close(); return; }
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
                                                isScanning = false;
                                            });
                                        }
                                    }
                                })
                                .addOnCompleteListener(task -> image.close());
                    } else { image.close(); }
                });
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle((LifecycleOwner) this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalysis);
            } catch (ExecutionException | InterruptedException e) { e.printStackTrace(); }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    private void loadUser() {
        userId = SessionManager.getInstance(requireContext()).getUserId();
    }

    private void handleEditMode() {
        if (getArguments() == null || getArguments().getInt("id", -1) == -1) return;
        isEdit = true;
        itemId = getArguments().getInt("id");
        itemName.setText(getArguments().getString("name"));
        expiryDate.setText(getArguments().getString("expiry"));
        String type = getArguments().getString("type");
        if (type != null) {
            foodType.setText(type, false);
        }
        String imageName = getArguments().getString("image");
        if (imageName != null && !imageName.isEmpty()) {
            ivPreview.setVisibility(View.VISIBLE);
            String finalUrl = imageName.startsWith("http") ? imageName : IMAGE_BASE_URL + imageName;
            Glide.with(this).load(finalUrl).placeholder(R.drawable.ic_placeholder).into(ivPreview);
        }
        textView44.setText("Update Item");
        btnAdd.setText("Update Item");
    }

    private void setupSpinner() {
        String[] foodTypes = {"Dairy", "Meat", "Poultry", "Seafood", "Vegetable", "Fruit", "Grains", "Bakery", "Canned Goods", "Snacks", "Beverages", "Condiments", "Frozen Foods", "Others"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, foodTypes);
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

    private void setupButtons() {
        btnUpload.setOnClickListener(v -> imagePicker.launch("image/*"));
        btnAdd.setOnClickListener(v -> submitItem());
        btnCancel.setOnClickListener(v -> dismiss());
        etBarcode.setOnClickListener(v -> isScanning = true);
    }

    private void setupBarcodeWatcher() {
        etBarcode.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() >= 8) startProductFetch(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void startProductFetch(String barcode) {
        pbBarcodeLoading.setVisibility(View.VISIBLE);
        // Step 1: Try local database first
        fetchProductFromDatabase(barcode);
    }

    private void fetchProductFromDatabase(String barcode) {
        String localUrl = GET_PRODUCT_URL + barcode.trim() + "&user_id=" + userId;
        JsonObjectRequest localRequest = new JsonObjectRequest(Request.Method.GET, localUrl, null,
                response -> {
                    try {
                        if (response.optBoolean("success", false)) {
                            pbBarcodeLoading.setVisibility(View.GONE);
                            itemName.setText(response.optString("name", ""));
                            String type = response.optString("food_type", "");
                            if (!type.isEmpty()) {
                                foodType.setText(type, false);
                            }
                            String path = response.optString("image_path", "");
                            if (!path.isEmpty() && !path.equalsIgnoreCase("null")) {
                                externalImageUrl = path.startsWith("http") ? path : ""; 
                                String finalUrl = path.startsWith("http") ? path : IMAGE_BASE_URL + path;
                                Glide.with(this).load(finalUrl).placeholder(R.drawable.ic_placeholder).into(ivPreview);
                            }
                            Toast.makeText(requireContext(), "Product found in inventory", Toast.LENGTH_SHORT).show();
                        } else {
                            // Step 2: Fallback to Open Food Facts
                            fetchFromOpenFoodFacts(barcode);
                        }
                    } catch (Exception e) { fetchFromOpenFoodFacts(barcode); }
                },
                error -> fetchFromOpenFoodFacts(barcode)
        );
        Volley.newRequestQueue(requireContext()).add(localRequest);
    }

    private void fetchFromOpenFoodFacts(String barcode) {
        String url = OPEN_FOOD_FACTS_URL + barcode.trim() + ".json";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    pbBarcodeLoading.setVisibility(View.GONE);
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
                                    externalImageUrl = imageUrl; 
                                    Glide.with(this).load(imageUrl).placeholder(R.drawable.ic_placeholder).into(ivPreview);
                                }
                            } else {
                                Toast.makeText(requireContext(), "Item scanned is not familiar", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(requireContext(), "Item scanned is not familiar", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) { 
                        Toast.makeText(requireContext(), "Item scanned is not familiar", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    pbBarcodeLoading.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), "Item scanned is not familiar", Toast.LENGTH_SHORT).show();
                }
        );
        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void mapCategory(String categories) {
        String type = "Others";
        if (categories.contains("dairy") || categories.contains("milk") || categories.contains("cheese")) type = "Dairy";
        else if (categories.contains("meat")) type = "Meat";
        else if (categories.contains("poultry") || categories.contains("chicken")) type = "Poultry";
        else if (categories.contains("seafood") || categories.contains("fish")) type = "Seafood";
        else if (categories.contains("vegetable")) type = "Vegetable";
        else if (categories.contains("fruit")) type = "Fruit";
        else if (categories.contains("grain") || categories.contains("cereal")) type = "Grains";
        else if (categories.contains("bakery") || categories.contains("bread")) type = "Bakery";
        else if (categories.contains("canned")) type = "Canned Goods";
        else if (categories.contains("snack")) type = "Snacks";
        else if (categories.contains("beverage") || categories.contains("drink")) type = "Beverages";
        else if (categories.contains("condiment") || categories.contains("sauce")) type = "Condiments";
        else if (categories.contains("frozen")) type = "Frozen Foods";
        foodType.setText(type, false);
    }

    private void processImage(Uri uri) {
        isImageProcessing = true;
        new Thread(() -> {
            try {
                InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeStream(inputStream, null, options);
                inputStream.close();

                int scale = 1;
                int reqWidth = 600;
                int reqHeight = 600;
                if (options.outHeight > reqHeight || options.outWidth > reqWidth) {
                    final int halfHeight = options.outHeight / 2;
                    final int halfWidth = options.outWidth / 2;
                    while ((halfHeight / scale) >= reqHeight && (halfWidth / scale) >= reqWidth) {
                        scale *= 2;
                    }
                }

                options.inJustDecodeBounds = false;
                options.inSampleSize = scale;
                inputStream = requireContext().getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);
                inputStream.close();

                if (bitmap != null) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 60, baos);
                    byte[] imageBytes = baos.toByteArray();
                    encodedImage = Base64.encodeToString(imageBytes, Base64.NO_WRAP);
                }
            } catch (Exception e) {
                Log.e("AddItem", "Image processing failed", e);
            } finally {
                isImageProcessing = false;
            }
        }).start();
    }

    private void submitItem() {
        if (isImageProcessing) {
            Toast.makeText(requireContext(), "Still processing photo...", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = itemName.getText().toString().trim();
        String type = foodType.getText().toString().trim();
        String expiry = expiryDate.getText().toString().trim();
        String barcode = etBarcode.getText().toString().trim();

        if (name.isEmpty() || expiry.isEmpty()) {
            Toast.makeText(requireContext(), "Required fields missing", Toast.LENGTH_SHORT).show();
            return;
        }

        btnAdd.setEnabled(false);
        btnAdd.setText("Saving...");

        String url = isEdit ? UPDATE_ITEM_URL : ADD_ITEM_URL;
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    btnAdd.setEnabled(true);
                    btnAdd.setText(isEdit ? "Update Item" : "Add Item");
                    if (response.trim().equalsIgnoreCase("success")) {
                        Toast.makeText(requireContext(), "Success", Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onItemSaved(); 
                        dismiss();
                    } else {
                        Toast.makeText(requireContext(), response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    btnAdd.setEnabled(true);
                    btnAdd.setText(isEdit ? "Update Item" : "Add Item");
                    Toast.makeText(requireContext(), "Network Error", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("name", name);
                params.put("type", type);
                params.put("expiry", expiry);
                
                String imageValue = !encodedImage.isEmpty() ? encodedImage : externalImageUrl;
                params.put("image", imageValue); 
                
                params.put("barcode", barcode);
                if (isEdit) params.put("item_id", String.valueOf(itemId)); 
                return params;
            }
        };
        
        request.setRetryPolicy(new DefaultRetryPolicy(30000, 0, 1f));
        Volley.newRequestQueue(requireContext()).add(request);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) cameraExecutor.shutdown();
    }
}
