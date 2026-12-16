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
        setContentView(R.layout.activity_profile);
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
    }
}
