package com.example.nutriscan;

import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import java.io.File;
import java.util.Arrays;
import java.util.List;

public class ScanActivity extends AppCompatActivity {
    private ImageView ivPreview;
    private TextView tvStatus, tvLabels;
    private Uri photoUri;
    private Uri selectedUri;
    private TextView tvResult;
    private com.google.android.material.button.MaterialButton btnAnalyze;
    private org.json.JSONObject lastResult;
    private com.google.android.material.button.MaterialButton btnSave;

    private static final List<String> FOOD_WORDS = Arrays.asList(
            "food", "dish", "cuisine", "meal", "fruit", "vegetable", "ingredient",
            "baked goods", "snack", "dessert", "fast food", "bread", "pizza",
            "drink", "beverage", "produce", "cooking", "recipe", "staple food",
            "junk food", "comfort food", "finger food", "salad", "rice", "meat");

    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && photoUri != null) showImage(photoUri);
            });

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) showImage(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        ivPreview = findViewById(R.id.ivPreview);
        tvStatus = findViewById(R.id.tvStatus);
        tvLabels = findViewById(R.id.tvLabels);
        tvResult = findViewById(R.id.tvResult);
        btnAnalyze = findViewById(R.id.btnAnalyze);
        btnSave = findViewById(R.id.btnSave);

        findViewById(R.id.btnCamera).setOnClickListener(v -> openCamera());
        findViewById(R.id.btnGallery).setOnClickListener(v -> galleryLauncher.launch("image/*"));
    }

    private void openCamera() {
        try {
            File file = File.createTempFile("scan_", ".jpg", getCacheDir());
            photoUri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", file);
            cameraLauncher.launch(photoUri);
        } catch (Exception e) {
            Toast.makeText(this, "Camera error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showImage(Uri uri) {
        selectedUri = uri;
        ivPreview.setImageURI(uri);
    }
}