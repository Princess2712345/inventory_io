package com.example.myinventory;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder> {

    private List<ActivityItem> activityList;

    public ActivityAdapter(List<ActivityItem> activityList) {
        this.activityList = activityList;
    }

    @NonNull
    @Override
    public ActivityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_activity, parent, false);
        return new ActivityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActivityViewHolder holder, int position) {
        ActivityItem item = activityList.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvTime.setText(item.getTime());
        holder.tvQty.setText(item.getQuantity()); // Updated getter name

        // Display the user who performed the action
        holder.tvPerformedBy.setText(item.getPerformedBy());

        // Set dot color dynamically
        GradientDrawable background = (GradientDrawable) holder.viewStatus.getBackground();
        background.setColor(item.getColor());
    }

    @Override
    public int getItemCount() { return activityList.size(); }

    static class ActivityViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime, tvQty, tvPerformedBy; // Added tvPerformedBy
        View viewStatus;

        public ActivityViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvActivityTitle);
            tvTime = itemView.findViewById(R.id.tvActivityTime);
            tvQty = itemView.findViewById(R.id.tvActivityQty);
            tvPerformedBy = itemView.findViewById(R.id.tvPerformedBy); // Ensure this ID exists in your XML
            viewStatus = itemView.findViewById(R.id.viewStatusColor);
        }
    }
}