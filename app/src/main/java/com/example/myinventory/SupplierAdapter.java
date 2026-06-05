package com.example.myinventory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SupplierAdapter extends RecyclerView.Adapter<SupplierAdapter.SupplierViewHolder> {

    public interface OnSupplierClickListener {
        void onViewDetails(Supplier supplier);
    }

    private final List<Supplier> suppliers;
    private final OnSupplierClickListener listener;

    public SupplierAdapter(List<Supplier> suppliers, OnSupplierClickListener listener) {
        this.suppliers = suppliers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SupplierViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_supplier_row, parent, false);
        return new SupplierViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SupplierViewHolder holder, int position) {
        Supplier supplier = suppliers.get(position);
        holder.tvSupplierName.setText(supplier.getName());
        holder.tvSupplierContact.setText(supplier.getContact());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onViewDetails(supplier);
        });
    }

    @Override
    public int getItemCount() {
        return suppliers.size();
    }

    static class SupplierViewHolder extends RecyclerView.ViewHolder {
        TextView tvSupplierName, tvSupplierContact;

        SupplierViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSupplierName = itemView.findViewById(R.id.tvSupplierName);
            tvSupplierContact = itemView.findViewById(R.id.tvSupplierContact);
        }
    }
}
