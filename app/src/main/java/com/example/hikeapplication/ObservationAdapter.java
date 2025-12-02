package com.example.hikeapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import android.widget.Button;
public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder> {
    private List<Observation> observationList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public ObservationAdapter(List<Observation> observationList, OnItemClickListener listener) {
        this.observationList = observationList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ObservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_observation, parent, false);
        return new ObservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObservationViewHolder holder, int position) {
        Observation observation = observationList.get(position);

        holder.observationText.setText(observation.getObservation());
        holder.timeText.setText(observation.getTime());

        // Handle comments - show preview or "No comments"
        String comments = observation.getComments();
        if (comments != null && !comments.isEmpty()) {
            // Show first 30 characters of comments as preview
            String commentsPreview = comments.length() > 30 ?
                    comments.substring(0, 30) + "..." : comments;
            holder.commentsText.setText("Comments: " + commentsPreview);
            holder.commentsText.setVisibility(View.VISIBLE); // Make it visible
        } else {
            holder.commentsText.setVisibility(View.GONE); // Hide it when no comments
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });

        holder.editButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return observationList.size();
    }

    public static class ObservationViewHolder extends RecyclerView.ViewHolder {
        TextView observationText, timeText, commentsText;
        Button editButton;

        public ObservationViewHolder(@NonNull View itemView) {
            super(itemView);
            observationText = itemView.findViewById(R.id.observationText);
            timeText = itemView.findViewById(R.id.timeText);
            commentsText = itemView.findViewById(R.id.commentsText);
            editButton = itemView.findViewById(R.id.editButton);
        }
    }

    public void updateData(List<Observation> newObservationList) {
        this.observationList = newObservationList;
        notifyDataSetChanged();
    }
}
