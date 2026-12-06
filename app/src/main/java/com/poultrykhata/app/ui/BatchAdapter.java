package com.poultrykhata.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.poultrykhata.app.R;
import com.poultrykhata.app.data.BatchSummary;
import com.poultrykhata.app.util.Dates;
import com.poultrykhata.app.util.Fmt;

import java.util.ArrayList;
import java.util.List;

public class BatchAdapter extends RecyclerView.Adapter<BatchAdapter.Holder> {

    public interface OnBatchClick {
        void onClick(BatchSummary summary);
    }

    private final List<BatchSummary> items = new ArrayList<>();
    private final OnBatchClick listener;

    public BatchAdapter(OnBatchClick listener) {
        this.listener = listener;
    }

    public void setItems(List<BatchSummary> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_batch, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        BatchSummary s = items.get(position);
        h.tvCode.setText(s.batch.batchCode);
        h.tvStatus.setText(s.batch.status);
        h.tvSub.setText(s.shedName + " · " + s.batch.breed + " · "
                + Fmt.count(s.batch.chickCount) + " chicks · started " + Dates.format(s.batch.startDate));

        if (s.isActive()) {
            h.tvDay.setText(String.valueOf(Dates.dayNo(s.batch.startDate, Dates.today())));
        } else if (s.batch.closeDate != null) {
            h.tvDay.setText(String.valueOf(Dates.dayNo(s.batch.startDate, s.batch.closeDate)));
        } else {
            h.tvDay.setText("-");
        }
        h.tvLive.setText(Fmt.count(s.live()));
        h.tvMort.setText(Fmt.pct(s.mortalityPct()));
        h.itemView.setOnClickListener(v -> listener.onClick(s));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView tvCode, tvStatus, tvSub, tvDay, tvLive, tvMort;

        Holder(@NonNull View v) {
            super(v);
            tvCode = v.findViewById(R.id.tvCode);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvSub = v.findViewById(R.id.tvSub);
            tvDay = v.findViewById(R.id.tvDay);
            tvLive = v.findViewById(R.id.tvLive);
            tvMort = v.findViewById(R.id.tvMort);
        }
    }
}
