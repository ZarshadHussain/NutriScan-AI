
package com.example.nutriscan;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {

    public interface OnDelete {
        void onDelete(ScanItem item, int position);
    }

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
    public int getItemCount() {
        return items.size();
    }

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
