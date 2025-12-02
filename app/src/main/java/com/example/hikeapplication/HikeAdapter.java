package com.example.hikeapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import android.widget.Button;

public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.HikeViewHolder> {

    private List<Hike> hikeList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onEditClick(int position);
    }

    public HikeAdapter(List<Hike> hikeList, OnItemClickListener listener) {
        this.hikeList = hikeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hike, parent, false);
        return new HikeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HikeViewHolder holder, int position) {
        Hike hike = hikeList.get(position);

        holder.hikeNameText.setText(hike.getName());
        holder.difficultyText.setText(hike.getDifficulty());
        holder.locationText.setText(hike.getLocation());
        holder.dateText.setText(hike.getDate());
        holder.lengthText.setText(hike.getFormattedLength());
        holder.parkingText.setText("Parking: " + hike.getParking());

        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });

        holder.editItemButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return hikeList.size();
    }

    public static class HikeViewHolder extends RecyclerView.ViewHolder {
        TextView hikeNameText, difficultyText, locationText, dateText, lengthText, parkingText;
        Button editItemButton;
        public HikeViewHolder(@NonNull View itemView) {
            super(itemView);
            hikeNameText = itemView.findViewById(R.id.hikeNameText);
            difficultyText = itemView.findViewById(R.id.difficultyText);
            locationText = itemView.findViewById(R.id.locationText);
            dateText = itemView.findViewById(R.id.dateText);
            lengthText = itemView.findViewById(R.id.lengthText);
            parkingText = itemView.findViewById(R.id.parkingText);
            editItemButton = itemView.findViewById(R.id.editItemButton);
        }
    }

    public void updateData(List<Hike> newHikeList) {
        this.hikeList = newHikeList;
        notifyDataSetChanged();
    }
}
