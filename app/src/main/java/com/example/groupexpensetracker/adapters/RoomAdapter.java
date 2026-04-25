package com.example.groupexpensetracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.groupexpensetracker.R;
import com.example.groupexpensetracker.models.Room;

import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.ViewHolder> {

    public interface OnRoomClickListener {
        void onRoomClick(Room room);
        void onRoomDelete(Room room);
    }

    private final List<Room> rooms;
    private final String currentUserFullName;
    private final OnRoomClickListener listener;

    public RoomAdapter(List<Room> rooms, String currentUserFullName, OnRoomClickListener listener) {
        this.rooms = rooms;
        this.currentUserFullName = currentUserFullName;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Room room = rooms.get(position);
        h.tvName.setText(room.getName());
        h.tvCode.setText("Code: " + room.getCode());
        h.tvMembers.setText(room.getMemberCount() + " members");
        h.tvTotal.setText(String.format("\u20B9%.2f", room.getTotalAmount()));
        h.tvCreatedBy.setText("by " + room.getCreatedBy());
        h.card.setOnClickListener(v -> listener.onRoomClick(room));

        boolean isCreator = currentUserFullName.equals(room.getCreatedBy());
        h.btnDelete.setVisibility(isCreator ? View.VISIBLE : View.GONE);
        h.btnDelete.setOnClickListener(v -> listener.onRoomDelete(room));
    }

    @Override public int getItemCount() { return rooms.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCode, tvMembers, tvTotal, tvCreatedBy;
        CardView card;
        ImageButton btnDelete;

        ViewHolder(View v) {
            super(v);
            tvName      = v.findViewById(R.id.tv_room_name);
            tvCode      = v.findViewById(R.id.tv_room_code);
            tvMembers   = v.findViewById(R.id.tv_room_members);
            tvTotal     = v.findViewById(R.id.tv_room_total);
            tvCreatedBy = v.findViewById(R.id.tv_room_created_by);
            card        = v.findViewById(R.id.card_room);
            btnDelete   = v.findViewById(R.id.btn_delete_room);
        }
    }
}
