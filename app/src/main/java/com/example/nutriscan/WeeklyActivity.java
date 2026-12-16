package com.example.nutriscan;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.BarChart;
public class WeeklyActivity extends AppCompatActivity {
    private BarChart chart;
    private TextView tvAvg, tvTotal, tvInsight;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly);
        chart = findViewById(R.id.barChart);
        tvAvg = findViewById(R.id.tvAvg);
        tvTotal = findViewById(R.id.tvTotal);
        tvInsight = findViewById(R.id.tvInsight);
        findViewById(R.id.btnInsight).setOnClickListener(v -> askAI());
    }
    private void askAI() {
    }
}
