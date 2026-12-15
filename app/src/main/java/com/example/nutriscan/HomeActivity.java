package com.example.nutriscan;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {
    private TextView tvWelcome, tvCalories;
    private ProgressBar progressCalories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvCalories = findViewById(R.id.tvCalories);
        progressCalories = findViewById(R.id.progressCalories);
    }
}