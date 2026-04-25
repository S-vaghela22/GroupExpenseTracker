package com.example.groupexpensetracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.groupexpensetracker.R;
import com.example.groupexpensetracker.models.Expense;

import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    public interface OnExpenseDeleteListener {
        void onDeleteExpense(Expense expense);
    }

    private final List<Expense> expenses;
    private final OnExpenseDeleteListener listener;

    public ExpenseAdapter(List<Expense> expenses, OnExpenseDeleteListener listener) {
        this.expenses = expenses;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Expense e = expenses.get(position);
        h.tvTitle.setText(e.getTitle());
        h.tvAmount.setText(String.format("₹%.2f", e.getAmount()));
        h.tvPaidBy.setText("Paid by: " + e.getPaidBy());
        h.tvCategory.setText(e.getCategory() != null ? e.getCategory() : "");
        h.tvDate.setText(e.getDate());
        h.tvNote.setText(e.getNote() != null && !e.getNote().isEmpty() ? e.getNote() : "");
        h.btnDelete.setOnClickListener(v -> listener.onDeleteExpense(e));
    }

    @Override public int getItemCount() { return expenses.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAmount, tvPaidBy, tvCategory, tvDate, tvNote;
        ImageButton btnDelete;

        ViewHolder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tv_expense_title);
            tvAmount = v.findViewById(R.id.tv_expense_amount);
            tvPaidBy = v.findViewById(R.id.tv_expense_paid_by);
            tvCategory = v.findViewById(R.id.tv_expense_category);
            tvDate = v.findViewById(R.id.tv_expense_date);
            tvNote = v.findViewById(R.id.tv_expense_note);
            btnDelete = v.findViewById(R.id.btn_delete_expense);
        }
    }
}
