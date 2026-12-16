package com.example.nutriscan;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {

    public interface OnDelete { void onDelete(ScanItem item, int position); }

    private final List<ScanItem> items;
    private final OnDelete listener;

    public HistoryAdapter(List<ScanItem> items, OnDelete listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ScanItem it = items.get(position);
        h.tvName.setText(it.foodName);
        h.tvDate.setText(it.dateText);
        h.tvCal.setText(it.calories + " kcal");
        h.tvMacros.setText(String.format(Locale.US,
                "Protein %.0fg  •  Carbs %.0fg  •  Fats %.0fg", it.protein, it.carbs, it.fats));
        h.btnDelete.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onDelete(items.get(pos), pos);
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvDate, tvCal, tvMacros;
        View btnDelete;
        VH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvItemName);
            tvDate = v.findViewById(R.id.tvItemDate);
            tvCal = v.findViewById(R.id.tvItemCal);
            tvMacros = v.findViewById(R.id.tvItemMacros);
            btnDelete = v.findViewById(R.id.btnItemDelete);
        }
    }
}