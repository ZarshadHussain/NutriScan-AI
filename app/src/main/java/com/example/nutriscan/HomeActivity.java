package com.example.nutriscan;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {
    private TextView tvWelcome, tvCalories, tvRemaining;
    private ProgressBar progressCalories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeHelper.apply(this);
        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvCalories = findViewById(R.id.tvCalories);
        tvRemaining = findViewById(R.id.tvRemaining);
        progressCalories = findViewById(R.id.progressCalories);

        findViewById(R.id.btnScan).setOnClickListener(v ->
                startActivity(new Intent(this, ScanActivity.class)));
        findViewById(R.id.btnHistory).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.btnWeekly).setOnClickListener(v ->
                startActivity(new Intent(this, WeeklyActivity.class)));

        findViewById(R.id.btnThemeHome).setOnClickListener(v -> {
            String[] names = {"Light", "Dark", "Black (AMOLED)"};
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Choose theme")
                    .setSingleChoiceItems(names, ThemeHelper.get(this), (d, which) -> {
                        ThemeHelper.set(this, which);
                        d.dismiss();
                        recreate();
                    }).show();
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("users").document(uid).get().addOnSuccessListener(doc -> {
            if (!doc.exists()) return;
            tvWelcome.setText(doc.getString("name"));
            Long goalL = doc.getLong("dailyCalorieGoal");
            final int goal = goalL == null ? 2000 : goalL.intValue();

            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            db.collection("users").document(uid).collection("scans")
                    .whereEqualTo("dateKey", today).get()
                    .addOnSuccessListener(snap -> {
                        int total = 0;
                        for (QueryDocumentSnapshot s : snap) {
                            Long c = s.getLong("calories");
                            if (c != null) total += c.intValue();
                        }
                        tvCalories.setText(total + " / " + goal + " kcal");
                        progressCalories.setMax(goal);
                        progressCalories.setProgress(Math.min(total, goal));
                        int left = goal - total;
                        tvRemaining.setText(left >= 0
                                ? left + " kcal remaining today"
                                : Math.abs(left) + " kcal over your goal");
                    });
        });
    }
}