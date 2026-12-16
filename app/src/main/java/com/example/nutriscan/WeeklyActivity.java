package com.example.nutriscan;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.*;
public class WeeklyActivity extends AppCompatActivity {
    private BarChart chart;
    private TextView tvAvg, tvTotal, tvInsight;
    private final int[] totals = new int[7];
    private final String[] labels = new String[7];
    private int goal = 2000;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly);
        chart = findViewById(R.id.barChart);
        tvAvg = findViewById(R.id.tvAvg);
        tvTotal = findViewById(R.id.tvTotal);
        tvInsight = findViewById(R.id.tvInsight);
        findViewById(R.id.btnInsight).setOnClickListener(v -> askAI());
        loadData();
    }
    private void loadData() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        SimpleDateFormat keyFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat dayFmt = new SimpleDateFormat("EEE", Locale.getDefault());
        final String[] keys = new String[7];
        for (int i = 0; i < 7; i++) {
            Calendar c = Calendar.getInstance();
            c.add(Calendar.DAY_OF_YEAR, -(6 - i));
            keys[i] = keyFmt.format(c.getTime());
            labels[i] = dayFmt.format(c.getTime());
        }
        db.collection("users").document(uid).get().addOnSuccessListener(doc -> {
            Long g = doc.getLong("dailyCalorieGoal");
            if (g != null) goal = g.intValue();
            db.collection("users").document(uid).collection("scans")
                    .whereGreaterThanOrEqualTo("dateKey", keys[0]).get()
                    .addOnSuccessListener(snap -> {
                        for (QueryDocumentSnapshot s : snap) {
                            String k = s.getString("dateKey");
                            Long cal = s.getLong("calories");
                            for (int i = 0; i < 7; i++) {
                                if (keys[i].equals(k) && cal != null) {
                                    totals[i] += cal.intValue();
                                }
                            }
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Could not load data: " + e.getMessage(),
                            Toast.LENGTH_LONG).show());
        });
    }
    private void askAI() {
    }
}
