package com.example.groupexpensetracker.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.groupexpensetracker.R;

import java.util.List;

/**
 * Summary list adapter.
 * Row format: [email, paid-amount, balance-text]
 *
 *   Gets ₹X     → green  (positive balance — owed money)
 *   Owes ₹X     → red    (negative balance — owes money)
 *   Settled ₹0  → grey   (no net movement)
 */
public class SummaryAdapter extends RecyclerView.Adapter<SummaryAdapter.ViewHolder> {

    private static final int COLOR_GETS    = Color.parseColor("#4CAF50");
    private static final int COLOR_OWES    = Color.parseColor("#F44336");
    private static final int COLOR_SETTLED = Color.parseColor("#9E9E9E");

    private final List<String[]> rows;

    public SummaryAdapter(List<String[]> rows) { this.rows = rows; }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_summary, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        String[] row = rows.get(position);
        h.tvName.setText(row[0]);
        h.tvPaid.setText("Paid: ₹" + row[1]);
        h.tvBalance.setText(row[2]);

        if (row[2].startsWith("Gets")) {
            h.tvBalance.setTextColor(COLOR_GETS);
        } else if (row[2].startsWith("Owes")) {
            h.tvBalance.setTextColor(COLOR_OWES);
        } else {
            h.tvBalance.setTextColor(COLOR_SETTLED); // "Settled ₹0.00"
        }
    }

    @Override public int getItemCount() { return rows.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPaid, tvBalance;
        ViewHolder(View v) {
            super(v);
            tvName    = v.findViewById(R.id.tv_summary_name);
            tvPaid    = v.findViewById(R.id.tv_summary_paid);
            tvBalance = v.findViewById(R.id.tv_summary_balance);
        }
    }
}
