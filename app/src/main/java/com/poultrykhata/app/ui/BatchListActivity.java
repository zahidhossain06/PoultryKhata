package com.poultrykhata.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.poultrykhata.app.R;
import com.poultrykhata.app.data.Batch;
import com.poultrykhata.app.data.BatchSummary;
import com.poultrykhata.app.util.AppExecutors;

import java.util.List;

public class BatchListActivity extends BaseActivity {
    private BatchAdapter adapter;
    private TextView tvEmpty;
    private MaterialButton btnTabActive, btnTabClosed;
    private String shownStatus = Batch.ACTIVE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireLogin()) return;

        setContentView(R.layout.activity_batch_list);
        setupTitle("Batches", true);

        tvEmpty = findViewById(R.id.tvEmpty);
        btnTabActive = findViewById(R.id.btnTabActive);
        btnTabClosed = findViewById(R.id.btnTabClosed);

        adapter = new BatchAdapter(summary -> {
            Intent i = new Intent(this, BatchDetailActivity.class);
            i.putExtra(BatchDetailActivity.EXTRA_BATCH_ID, summary.batch.batchId);
            startActivity(i);
        });
        RecyclerView recycler = findViewById(R.id.recyclerBatches);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        btnTabActive.setOnClickListener(v -> showTab(Batch.ACTIVE));
        btnTabClosed.setOnClickListener(v -> showTab(Batch.CLOSED));
        findViewById(R.id.btnNewBatch).setOnClickListener(
                v -> startActivity(new Intent(this, NewBatchActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isLoggedIn()) {
            showTab(shownStatus);
        }
    }

    private void showTab(String status) {
        shownStatus = status;
        boolean active = Batch.ACTIVE.equals(status);
        // The selected tab is filled, the other is an outline.
        styleTab(btnTabActive, active);
        styleTab(btnTabClosed, !active);

        final long farmId = session.farmId();
        AppExecutors.io(() -> {
            List<BatchSummary> list = db.batchDao().summaries(farmId, status);
            ui(() -> {
                adapter.setItems(list);
                if (list.isEmpty()) {
                    tvEmpty.setText(active
                            ? "No active batches yet.\nTap New batch to start one."
                            : "No closed batches yet.");
                    tvEmpty.setVisibility(android.view.View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(android.view.View.GONE);
                }
            });
        });
    }

    private void styleTab(MaterialButton b, boolean selected) {
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                selected ? getColor(R.color.pk_green) : android.graphics.Color.TRANSPARENT));
        b.setTextColor(selected ? android.graphics.Color.WHITE : getColor(R.color.pk_green));
    }
}
