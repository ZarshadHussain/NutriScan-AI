
package com.example.nutriscan;

import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

public class HistoryAdapter {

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
