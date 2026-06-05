package com.example.myinventory;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    public interface OnItemActionListener {
        void onViewDetails(InventoryItem item);
        void onDeleteItem(InventoryItem item);
    }

    private final List<InventoryItem> itemList;
    private final OnItemActionListener listener;

    public ItemAdapter(List<InventoryItem> itemList, OnItemActionListener listener) {
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        InventoryItem item = itemList.get(position);
        holder.tvItemName.setText(item.getItemName());
        holder.tvItemSku.setText(item.getSku());
        holder.tvItemCategory.setText(item.getItemCategory());
        holder.tvItemQuantity.setText(item.getQuantityLabel());

        String status = item.getStockStatus();
        holder.tvStockStatus.setText(status);

        int colorRes = "Out of Stock".equals(status) ? R.color.stock_out
                : "Low Stock".equals(status) ? R.color.stock_low : R.color.stock_ok;
        int color = ContextCompat.getColor(holder.itemView.getContext(), colorRes);
        holder.tvStockStatus.setTextColor(color);
        holder.itemIconIndicator.setBackgroundColor(Color.argb(30, Color.red(color), Color.green(color), Color.blue(color)));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onViewDetails(item);
        });
        holder.btnDeleteItem.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteItem(item);
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemName, tvItemSku, tvItemCategory, tvItemQuantity, tvStockStatus;
        View itemIconIndicator;
        ImageButton btnDeleteItem;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvItemSku = itemView.findViewById(R.id.tvItemSku);
            tvItemCategory = itemView.findViewById(R.id.tvItemCategory);
            tvItemQuantity = itemView.findViewById(R.id.tvItemQuantity);
            tvStockStatus = itemView.findViewById(R.id.tvStockStatus);
            itemIconIndicator = itemView.findViewById(R.id.itemIconIndicator);
            btnDeleteItem = itemView.findViewById(R.id.btnDeleteItem);
        }
    }
}
