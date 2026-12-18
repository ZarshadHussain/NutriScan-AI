package com.example.nutriscan;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.LimitLine;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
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
        ThemeHelper.apply(this);
        setContentView(R.layout.activity_weekly);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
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
                                if (keys[i].equals(k) && cal != null) totals[i] += cal.intValue();
                            }
                        }
                        showChart();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Could not load data: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });
    }

    private void showChart() {
        List<BarEntry> entries = new ArrayList<>();
        int sum = 0;
        for (int i = 0; i < 7; i++) {
            entries.add(new BarEntry(i, totals[i]));
            sum += totals[i];
        }
        tvTotal.setText(sum + " kcal");
        tvAvg.setText((sum / 7) + " kcal");

        BarDataSet set = new BarDataSet(entries, "Calories");
        set.setColor(Color.parseColor("#2E7D32"));
        set.setValueTextSize(11f);
        BarData data = new BarData(set);
        data.setBarWidth(0.6f);
        chart.setData(data);

        XAxis x = chart.getXAxis();
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setGranularity(1f);
        x.setDrawGridLines(false);

        chart.getAxisRight().setEnabled(false);
        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisLeft().removeAllLimitLines();
        LimitLine ll = new LimitLine(goal, "Goal " + goal);
        ll.setLineColor(Color.parseColor("#C62828"));
        ll.setLineWidth(1.5f);
        ll.enableDashedLine(10f, 8f, 0f);
        ll.setTextColor(Color.parseColor("#C62828"));
        chart.getAxisLeft().addLimitLine(ll);

        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.animateY(800);
        int txt = ThemeHelper.get(this) == ThemeHelper.LIGHT
                ? android.graphics.Color.DKGRAY : android.graphics.Color.WHITE;
        chart.getXAxis().setTextColor(txt);
        chart.getAxisLeft().setTextColor(txt);
        set.setValueTextColor(txt);
        chart.invalidate();
    }

    private void askAI() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 7; i++) sb.append(labels[i]).append(": ").append(totals[i]).append(" kcal, ");
        String prompt = "You are a friendly nutrition coach. My daily calorie goal is " + goal
                + " kcal. My calories for the last 7 days: " + sb
                + "Give me a short weekly analysis and exactly 3 practical tips in simple English. "
                + "Use plain text, no markdown symbols, under 90 words.";

        tvInsight.setText("AI is analysing your week...");
        GeminiHelper.askText(prompt, new GeminiHelper.TextCallback() {
            @Override
            public void onSuccess(String text) {
                runOnUiThread(() -> tvInsight.setText(text));
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> tvInsight.setText("AI error: " + message));
            }
        });
    }
}