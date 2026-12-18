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
    private boolean labelMode = false;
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
                if (uri != null) {
                    if (labelMode) { labelMode = false; readLabel(uri); }
                    else showImage(uri);
                }
            });
    private final ActivityResultLauncher<android.content.Intent> voiceLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), res -> {
                if (res.getResultCode() == RESULT_OK && res.getData() != null) {
                    java.util.ArrayList<String> r = res.getData()
                            .getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);
                    if (r != null && !r.isEmpty()) analyzeDescription("Food: " + r.get(0));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeHelper.apply(this);
        setContentView(R.layout.activity_scan);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        ivPreview = findViewById(R.id.ivPreview);
        tvStatus = findViewById(R.id.tvStatus);
        tvLabels = findViewById(R.id.tvLabels);
        tvResult = findViewById(R.id.tvResult);
        btnAnalyze = findViewById(R.id.btnAnalyze);
        btnAnalyze.setOnClickListener(v -> analyzeWithGemini());
        btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> saveToHistory());

        findViewById(R.id.btnCamera).setOnClickListener(v -> openCamera());
        findViewById(R.id.btnGallery).setOnClickListener(v -> {
            labelMode = false;
            galleryLauncher.launch("image/*");
        });
        findViewById(R.id.btnLabel).setOnClickListener(v -> {
            labelMode = true;
            galleryLauncher.launch("image/*");
        });
        findViewById(R.id.btnVoice).setOnClickListener(v -> {
            android.content.Intent i = new android.content.Intent(
                    android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Say what you ate, e.g. 2 roti and daal");
            try {
                voiceLauncher.launch(i);
            } catch (Exception e) {
                Toast.makeText(this, "Voice input not available", Toast.LENGTH_SHORT).show();
            }
        });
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
    private void analyzeWithGemini() {
        if (selectedUri == null) return;
        btnAnalyze.setEnabled(false);
        tvResult.setText("AI is analyzing your food...");

        GeminiHelper.analyze(this, selectedUri, new GeminiHelper.Callback() {
            @Override
            public void onSuccess(org.json.JSONObject r) {
                runOnUiThread(() -> {
                    btnAnalyze.setEnabled(true);
                    lastResult = r;
                    btnSave.setEnabled(!"Not food".equalsIgnoreCase(r.optString("foodName")));
                    tvResult.setText(
                            r.optString("foodName") + " (" + r.optString("servingSize") + ")\n\n"
                                    + "Calories: " + r.optInt("calories") + " kcal\n"
                                    + "Protein: " + r.optDouble("protein") + " g\n"
                                    + "Carbs: " + r.optDouble("carbs") + " g\n"
                                    + "Fats: " + r.optDouble("fats") + " g\n\n"
                                    + "Tip: " + r.optString("advice"));
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    btnAnalyze.setEnabled(true);
                    tvResult.setText("AI error: " + message);
                });
            }
        });
    }

    private void saveToHistory() {
        if (lastResult == null) return;
        com.google.firebase.auth.FirebaseUser u =
                com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) return;

        java.util.Map<String, Object> d = new java.util.HashMap<>();
        d.put("foodName", lastResult.optString("foodName"));
        d.put("servingSize", lastResult.optString("servingSize"));
        d.put("calories", (long) lastResult.optInt("calories"));
        d.put("protein", lastResult.optDouble("protein"));
        d.put("carbs", lastResult.optDouble("carbs"));
        d.put("fats", lastResult.optDouble("fats"));
        d.put("advice", lastResult.optString("advice"));
        d.put("timestamp", com.google.firebase.Timestamp.now());
        d.put("dateKey", new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .format(new java.util.Date()));

        btnSave.setEnabled(false);
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users").document(u.getUid()).collection("scans").add(d)
                .addOnSuccessListener(ref ->
                        Toast.makeText(this, "Saved to history", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
    private void readLabel(Uri uri) {
        selectedUri = uri;
        ivPreview.setImageURI(uri);
        tvStatus.setText("Reading nutrition label (on-device OCR)...");
        try {
            InputImage image = InputImage.fromFilePath(this, uri);
            com.google.mlkit.vision.text.TextRecognizer rec =
                    com.google.mlkit.vision.text.TextRecognition.getClient(
                            com.google.mlkit.vision.text.latin.TextRecognizerOptions.DEFAULT_OPTIONS);
            rec.process(image)
                    .addOnSuccessListener(t -> {
                        String txt = t.getText().trim();
                        if (txt.isEmpty()) {
                            tvStatus.setText("No text found. Try a clearer photo.");
                        } else {
                            tvStatus.setText("Label text found \u2713");
                            analyzeDescription("Nutrition label text: " + txt);
                        }
                    })
                    .addOnFailureListener(e -> tvStatus.setText("OCR failed: " + e.getMessage()));
        } catch (Exception e) {
            tvStatus.setText("Could not read image: " + e.getMessage());
        }
    }

    private void analyzeDescription(String description){
            tvResult.setText("AI is analyzing...");
            GeminiHelper.analyzeText(description, new GeminiHelper.Callback() {
                @Override
                public void onSuccess(org.json.JSONObject r) {
                    runOnUiThread(() -> {
                        lastResult = r;
                        btnSave.setEnabled(true);
                        tvResult.setText(
                                r.optString("foodName") + " (" + r.optString("servingSize") + ")\n\n"
                                        + "Calories: " + r.optInt("calories") + " kcal\n"
                                        + "Protein: " + r.optDouble("protein") + " g\n"
                                        + "Carbs: " + r.optDouble("carbs") + " g\n"
                                        + "Fats: " + r.optDouble("fats") + " g\n\n"
                                        + "Tip: " + r.optString("advice"));
                    });
                }

                @Override
                public void onError(String message) {
                    runOnUiThread(() -> tvResult.setText("AI error: " + message));
                }
            });
        }
}