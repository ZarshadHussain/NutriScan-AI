package com.example.nutriscan;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;
public class HistoryActivity extends AppCompatActivity {
    private final List<ScanItem> items = new ArrayList<>();
    private HistoryAdapter adapter;
    private TextView tvEmpty, tvCount;
    private CollectionReference scans;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvCount = findViewById(R.id.tvCount);
        RecyclerView rv = findViewById(R.id.rvHistory);
        rv.setLayoutManager(new LinearLayoutManager(this));
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        scans = FirebaseFirestore.getInstance()
                .collection("users").document(uid).collection("scans");
        adapter = new HistoryAdapter(items, (item, pos) -> {});
        rv.setAdapter(adapter);
    }
}
