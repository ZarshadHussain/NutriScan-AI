
package com.example.nutriscan;

import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryAdapter {

    public interface OnDelete {
        void onDelete(ScanItem item, int position);
    }

    private final List<ScanItem> items;
    private final OnDelete listener;

    public HistoryAdapter(List<ScanItem> items, OnDelete listener) {
        this.items = items;
        this.listener = listener;
    }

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
