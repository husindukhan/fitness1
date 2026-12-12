package com.example.fitness;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {

    public interface OnWorkoutClickListener {
        void onFavoriteClick(Workout wrk);
    }

    private final Context context;
    private final List<Workout> workoutList;
    private final OnWorkoutClickListener listener;

    public WorkoutAdapter(Context context, List<Workout> workoutList, OnWorkoutClickListener listener) {
        this.context = context;
        this.workoutList = workoutList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_workout, parent, false);
        return new WorkoutViewHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        Workout wrk = workoutList.get(position);
        holder.tvName.setText(wrk.getName());
        holder.tvType.setText(wrk.getType());

        // Glide downloads the thumbnail image from its URL and shows it
        Glide.with(holder.itemView.getContext())
                .load(wrk.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivItem);

        // Favorite button click
        if (listener != null) {
            holder.btnAddFavorite.setOnClickListener(v -> listener.onFavoriteClick(wrk));
        }

        // Click row to show tutorial images and details dialog
        holder.itemView.setOnClickListener(v -> {
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_workout_details, null);
            
            ImageView ivTutorial1 = dialogView.findViewById(R.id.ivTutorial1);
            ImageView ivTutorial2 = dialogView.findViewById(R.id.ivTutorial2);
            TextView tvDialogDetails = dialogView.findViewById(R.id.tvDialogDetails);

            // Load Tutorial Image 1
            Glide.with(context)
                    .load(wrk.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(ivTutorial1);

            // Load Tutorial Image 2
            Glide.with(context)
                    .load(wrk.getImageUrl2())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(ivTutorial2);

            // Set Details Text
            String details = "Exercise: " + wrk.getName() + "\n" +
                    "Type: " + wrk.getType() + "\n" +
                    "Muscle Group: " + wrk.getMuscleGroup() + "\n\n" +
                    "Steps / Tutorial:\n" + wrk.getDescription();
            tvDialogDetails.setText(details);

            new AlertDialog.Builder(context)
                    .setTitle(wrk.getName())
                    .setView(dialogView)
                    .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return workoutList.size();
    }

    // ViewHolder keeps the views of one row so we find them only once
    public static class WorkoutViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvType;
        ImageView ivItem;
        Button btnAddFavorite;

        public WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvWorkoutName);
            tvType = itemView.findViewById(R.id.tvWorkoutType);
            ivItem = itemView.findViewById(R.id.ivWorkoutItem);
            btnAddFavorite = itemView.findViewById(R.id.btnAddFavorite);
        }
    }
}
