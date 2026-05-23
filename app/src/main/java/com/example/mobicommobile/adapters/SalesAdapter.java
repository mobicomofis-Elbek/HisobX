package com.example.mobicommobile.adapters;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobicommobile.R;
import com.example.mobicommobile.models.SaleModel;

import java.text.DecimalFormat;
import java.util.List;

public class SalesAdapter extends RecyclerView.Adapter<SalesAdapter.SaleViewHolder> {
    private List<SaleModel> saleList;
    private OnSaleClickListener listener;
    public SalesAdapter(List<SaleModel> saleList,
                        OnSaleClickListener listener) {
        this.saleList = saleList;
        this.listener = listener;
    }

    public interface OnSaleClickListener {
        void onSaleClick(SaleModel sale);
        void onSaleLongClick(SaleModel sale);
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sale, parent, false);

        return new SaleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        SaleModel sale = saleList.get(position);
        holder.txtDate.setText(sale.getDate());
        holder.txtUsd.setText("USD: " + formatMoney(sale.getUsdAmount()));
        holder.txtUzs.setText("UZS: " + formatMoney(sale.getUzsAmount()));
        holder.txtRate.setText("Rate: " + formatMoney(sale.getInternalRate()));

// totalUsd endi secondary analytics
        holder.txtTotal.setText("USD Eqv: " + formatMoney(sale.getTotalUsd()));
        holder.itemView.setOnClickListener(v -> listener.onSaleClick(sale));
        holder.itemView.setOnLongClickListener(v -> { listener.onSaleLongClick(sale); return true; });
    }

    @Override
    public int getItemCount() {
        return saleList.size();
    }

    public static class SaleViewHolder extends RecyclerView.ViewHolder {

        TextView txtDate, txtUsd, txtUzs, txtRate, txtTotal;

        public SaleViewHolder(@NonNull View itemView) {
            super(itemView);

            txtDate = itemView.findViewById(R.id.txtDate);
            txtUsd = itemView.findViewById(R.id.txtUsd);
            txtUzs = itemView.findViewById(R.id.txtUzs);
            txtRate = itemView.findViewById(R.id.txtRate);
            txtTotal = itemView.findViewById(R.id.txtTotal);
        }
    }

    private String formatMoney(double value) {
        DecimalFormat formatter = new DecimalFormat("#,###.##");
        return formatter.format(value);
    }
}