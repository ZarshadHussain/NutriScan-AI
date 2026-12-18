package com.example.nutriscan;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {
    private EditText etName, etWeight, etHeight, etGoal;
    private FirebaseFirestore db;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeHelper.apply(this);
        setContentView(R.layout.activity_profile);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnTheme).setOnClickListener(v -> showThemeDialog());
        db = FirebaseFirestore.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        uid = user.getUid();

        ((TextView) findViewById(R.id.tvEmail)).setText(user.getEmail());
        etName = findViewById(R.id.etName);
        etWeight = findViewById(R.id.etWeight);
        etHeight = findViewById(R.id.etHeight);
        etGoal = findViewById(R.id.etGoal);

        db.collection("users").document(uid).get().addOnSuccessListener(doc -> {
            if (!doc.exists()) return;
            etName.setText(doc.getString("name"));
            if (doc.getDouble("weight") != null) etWeight.setText(String.valueOf(doc.getDouble("weight")));
            if (doc.getDouble("height") != null) etHeight.setText(String.valueOf(doc.getDouble("height")));
            if (doc.getLong("dailyCalorieGoal") != null) etGoal.setText(String.valueOf(doc.getLong("dailyCalorieGoal")));
        });

        findViewById(R.id.btnSaveProfile).setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String w = etWeight.getText().toString().trim();
        String h = etHeight.getText().toString().trim();
        String g = etGoal.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(g)) {
            Toast.makeText(this, "Name and calorie goal are required", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("dailyCalorieGoal", Long.parseLong(g));
        if (!TextUtils.isEmpty(w)) data.put("weight", Double.parseDouble(w));
        if (!TextUtils.isEmpty(h)) data.put("height", Double.parseDouble(h));

        db.collection("users").document(uid).update(data)
                .addOnSuccessListener(a -> {
                    Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
    private void showThemeDialog() {
        String[] names = {"Light", "Dark", "Black (AMOLED)"};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Choose theme")
                .setSingleChoiceItems(names, ThemeHelper.get(this), (dialog, which) -> {
                    ThemeHelper.set(this, which);
                    dialog.dismiss();
                    recreate();
                })
                .show();
    }

}