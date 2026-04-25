package com.example.groupexpensetracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.groupexpensetracker.R;
import com.example.groupexpensetracker.models.MemberCheckboxItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for the "Split Among" participant checkbox list in AddExpenseActivity.
 */
public class ParticipantAdapter extends RecyclerView.Adapter<ParticipantAdapter.VH> {

    private final List<MemberCheckboxItem> items;

    public ParticipantAdapter(List<MemberCheckboxItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_participant_checkbox, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        MemberCheckboxItem item = items.get(position);
        h.checkBox.setText(item.getEmail());
        h.checkBox.setChecked(item.isSelected());

        // Avoid stale listener firing during rebind
        h.checkBox.setOnCheckedChangeListener(null);
        h.checkBox.setChecked(item.isSelected());
        h.checkBox.setOnCheckedChangeListener((btn, isChecked) ->
                items.get(h.getAdapterPosition()).setSelected(isChecked));
    }

    @Override
    public int getItemCount() { return items.size(); }

    /** Returns only the emails that are checked (normalised). */
    public List<String> getSelectedEmails() {
        List<String> selected = new ArrayList<>();
        for (MemberCheckboxItem item : items) {
            if (item.isSelected()) selected.add(item.getEmail().trim().toLowerCase());
        }
        return selected;
    }

    /** Select / deselect all items at once. */
    public void setAllSelected(boolean selected) {
        for (MemberCheckboxItem item : items) item.setSelected(selected);
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        VH(View v) {
            super(v);
            checkBox = v.findViewById(R.id.checkbox_member);
        }
    }
}
