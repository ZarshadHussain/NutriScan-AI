package com.example.nutriscan;

import android.net.Uri;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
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
}