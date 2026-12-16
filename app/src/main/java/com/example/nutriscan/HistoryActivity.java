package com.example.nutriscan;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
        loadHistory();
    }
    private void loadHistory() {
        scans.orderBy("timestamp", Query.Direction.DESCENDING).get()
                .addOnSuccessListener(snap -> {
                    items.clear();
                    SimpleDateFormat fmt = new SimpleDateFormat(
                            "dd MMM yyyy, hh:mm a", Locale.getDefault());
                    for (QueryDocumentSnapshot doc : snap) {
                        ScanItem it = new ScanItem();
                        it.id = doc.getId();
                        it.foodName = doc.getString("foodName");
                        it.servingSize = doc.getString("servingSize");
                        it.advice = doc.getString("advice");
                        Long c = doc.getLong("calories");
                        it.calories = c == null ? 0 : c.intValue();
                        it.protein = num(doc.getDouble("protein"));
                        it.carbs = num(doc.getDouble("carbs"));
                        it.fats = num(doc.getDouble("fats"));
                        Timestamp ts = doc.getTimestamp("timestamp");
                        it.dateText = ts == null ? "" : fmt.format(ts.toDate());
                        items.add(it);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not load history: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }
    private double num(Double d) {
        return d == null ? 0 : d;
    }
}
