package com.example.mobicommobile.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobicommobile.R;
import com.example.mobicommobile.models.SubmissionModel;

import java.text.DecimalFormat;
import java.util.List;

public class SubmissionAdapter
        extends RecyclerView.Adapter<SubmissionAdapter.ViewHolder> {

    public interface OnSubmissionClickListener {
        void onClick(SubmissionModel submission);
        void onLongClick(SubmissionModel submission);
    }

    private List<SubmissionModel> list;

    private OnSubmissionClickListener listener;

    public SubmissionAdapter(
            List<SubmissionModel> list,
            OnSubmissionClickListener listener
    ) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_submission, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        SubmissionModel item = list.get(position);

        holder.txtDate.setText(item.getDate());

        holder.txtUsd.setText(
                "USD: " + formatMoney(item.getUsdAmount()));

        holder.txtUzs.setText(
                "UZS: " + formatMoney(item.getUzsAmount()));

        holder.txtRate.setText(
                "Rate: " + formatMoney(item.getExternalRate()));

        holder.txtTotal.setText(
                "USD Eqv: " + formatMoney(item.getTotalUsd()));

        holder.txtNote.setText("Izoh: " + item.getNote());

        holder.itemView.setOnClickListener(v -> {
            listener.onClick(item);
        });

        holder.itemView.setOnLongClickListener(v -> {

            listener.onLongClick(item);

            return true;
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtDate, txtUsd, txtUzs,
                txtRate, txtTotal, txtNote;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtDate = itemView.findViewById(R.id.txtDate);
            txtUsd = itemView.findViewById(R.id.txtUsd);
            txtUzs = itemView.findViewById(R.id.txtUzs);
            txtRate = itemView.findViewById(R.id.txtRate);
            txtTotal = itemView.findViewById(R.id.txtTotal);
            txtNote = itemView.findViewById(R.id.txtNote);
        }
    }

    private String formatMoney(double value) {

        DecimalFormat formatter =
                new DecimalFormat("#,###.##");

        return formatter.format(value);
    }
}