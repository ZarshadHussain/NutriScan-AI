package com.example.nutriscan;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class HomeActivity extends AppCompatActivity {
    private TextView tvWelcome, tvCalories;
    private ProgressBar progressCalories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeHelper.apply(this);
        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvCalories = findViewById(R.id.tvCalories);
        progressCalories = findViewById(R.id.progressCalories);

        findViewById(R.id.btnScan).setOnClickListener(v ->
                startActivity(new Intent(this, ScanActivity.class)));
        findViewById(R.id.btnHistory).setOnClickListener(v ->
                Toast.makeText(this, "History coming soon", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.btnWeekly).setOnClickListener(v ->
                startActivity(new Intent(this, WeeklyActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUser();
    }

    private void loadUser() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;
                    tvWelcome.setText("Welcome, " + doc.getString("name"));
                    Long goal = doc.getLong("dailyCalorieGoal");
                    int g = goal == null ? 2000 : goal.intValue();
                    tvCalories.setText("0 / " + g + " kcal");
                    progressCalories.setMax(g);
                    progressCalories.setProgress(0);
                });
    }
}