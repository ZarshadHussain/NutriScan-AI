package com.example.nutriscan;

import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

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
        btnAnalyze.setEnabled(true);
        lastResult = null;
        btnSave.setEnabled(false);
        tvResult.setText("");
        tvStatus.setText("Analyzing photo...");
        tvLabels.setText("");
        checkWithMLKit(uri);
    }

    // On-device ML Kit model: works without internet
    private void checkWithMLKit(Uri uri) {
        try {
            InputImage image = InputImage.fromFilePath(this, uri);
            ImageLabeler labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS);

            labeler.process(image)
                    .addOnSuccessListener(labels -> {
                        boolean isFood = false;
                        StringBuilder sb = new StringBuilder();
                        int count = 0;
                        for (ImageLabel l : labels) {
                            String text = l.getText().toLowerCase(Locale.ROOT);
                            if (FOOD_WORDS.contains(text)) isFood = true;
                            if (count < 5) {
                                sb.append(l.getText()).append(" (")
                                        .append(Math.round(l.getConfidence() * 100))
                                        .append("%)\n");
                                count++;
                            }
                        }
                        if (isFood) {
                            tvStatus.setText("Food detected \u2713");
                        } else {
                            tvStatus.setText("No food detected. Try another photo.");
                        }
                        tvLabels.setText(sb.toString().trim());
                    })
                    .addOnFailureListener(e ->
                            tvStatus.setText("Analysis failed: " + e.getMessage()));
        } catch (Exception e) {
            tvStatus.setText("Could not read image: " + e.getMessage());
        }
    }
}