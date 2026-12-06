package com.poultrykhata.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.poultrykhata.app.R;
import com.poultrykhata.app.data.Batch;
import com.poultrykhata.app.data.BatchSummary;
import com.poultrykhata.app.data.DailyLog;
import com.poultrykhata.app.util.AppExecutors;
import com.poultrykhata.app.util.Dates;
import com.poultrykhata.app.util.Fmt;

import java.util.List;

public class BatchDetailActivity extends BaseActivity {
    public static final String EXTRA_BATCH_ID = "batch_id";
    private static final int RECENT_LOGS = 7;

    private long batchId;
    private BatchSummary current;

    private TextView tvTitle, tvSub, tvLive, tvMortality, tvDay, tvWeight, tvPlaced, tvDead, tvCulled, tvFeed, tvCost, tvNoLogs;
    private LinearLayout logsContainer;
    private com.google.android.material.button.MaterialButton btnAddLog, btnCloseBatch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireLogin()) return;

        batchId = getIntent().getLongExtra(EXTRA_BATCH_ID, -1);
        if (batchId < 0) {
            finish();
            return;
        }

        setContentView(R.layout.activity_batch_detail);
        setupTitle("Batch", true);

        tvTitle = findViewById(R.id.tvTitle);
        tvSub = findViewById(R.id.tvSub);
        tvLive = findViewById(R.id.tvLive);
        tvMortality = findViewById(R.id.tvMortality);
        tvDay = findViewById(R.id.tvDay);
        tvWeight = findViewById(R.id.tvWeight);
        tvPlaced = findViewById(R.id.tvPlaced);
        tvDead = findViewById(R.id.tvDead);
        tvCulled = findViewById(R.id.tvCulled);
        tvFeed = findViewById(R.id.tvFeed);
        tvCost = findViewById(R.id.tvCost);
        tvNoLogs = findViewById(R.id.tvNoLogs);
        logsContainer = findViewById(R.id.logsContainer);
        btnAddLog = findViewById(R.id.btnAddLog);
        btnCloseBatch = findViewById(R.id.btnCloseBatch);

        btnAddLog.setOnClickListener(v -> openLog(Dates.today()));
        btnCloseBatch.setOnClickListener(v -> confirmClose());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isLoggedIn()) {
            load();
        }
    }

    private void load() {
        AppExecutors.io(() -> {
            BatchSummary s = db.batchDao().summaryById(batchId);
            List<DailyLog> logs = db.dailyLogDao().recent(batchId, RECENT_LOGS);
            ui(() -> {
                if (s == null) {
                    finish();
                    return;
                }
                current = s;
                show(s, logs);
            });
        });
    }

    private void show(BatchSummary s, List<DailyLog> logs) {
        Batch b = s.batch;
        setTitle(b.batchCode);
        tvTitle.setText(b.batchCode + "  ·  " + b.status);
        tvSub.setText(s.shedName + " · " + b.breed + " · started " + Dates.format(b.startDate));

        tvLive.setText(Fmt.count(s.live()));
        tvMortality.setText(Fmt.pct(s.mortalityPct()));
        long dayForShow = s.isActive() ? Dates.today() : (b.closeDate != null ? b.closeDate : Dates.today());
        tvDay.setText(String.valueOf(Dates.dayNo(b.startDate, dayForShow)));
        tvWeight.setText(s.latestWeight > 0 ? Fmt.grams(s.latestWeight) : "not weighed");
        tvPlaced.setText(Fmt.count(b.chickCount));
        tvDead.setText(Fmt.count(s.dead));
        tvCulled.setText(Fmt.count(s.culled));
        tvFeed.setText(Fmt.kg(s.feedKgTotal));
        tvCost.setText("Chick cost: " + Fmt.money(b.costPerChick * b.chickCount)
                + " (" + Fmt.money(b.costPerChick) + " per chick)"
                + (b.chickSupplier != null && !b.chickSupplier.isEmpty() ? " · " + b.chickSupplier : ""));

        // A closed batch is read-only: no new logs and nothing to close again.
        btnAddLog.setVisibility(s.isActive() ? View.VISIBLE : View.GONE);
        btnCloseBatch.setVisibility(s.isActive() ? View.VISIBLE : View.GONE);

        logsContainer.removeAllViews();
        tvNoLogs.setVisibility(logs.isEmpty() ? View.VISIBLE : View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (DailyLog log : logs) {
            View row = inflater.inflate(R.layout.item_log, logsContainer, false);
            ((TextView) row.findViewById(R.id.tvLogDate)).setText(
                    Dates.format(log.logDate) + " · Day " + log.dayNo);
            String weight = log.avgWeightG > 0 ? " · " + Fmt.grams(log.avgWeightG) : "";
            ((TextView) row.findViewById(R.id.tvLogDetail)).setText(
                    "Dead " + log.mortality + " · Culled " + log.culling + weight);
            ((TextView) row.findViewById(R.id.tvLogFeed)).setText(Fmt.kg(log.feedKg));
            if (s.isActive()) {
                row.setOnClickListener(v -> openLog(log.logDate));
            } else {
                row.setClickable(false);
            }
            logsContainer.addView(row);
        }
    }

    private void openLog(long day) {
        Intent i = new Intent(this, DailyLogActivity.class);
        i.putExtra(DailyLogActivity.EXTRA_BATCH_ID, batchId);
        i.putExtra(DailyLogActivity.EXTRA_DAY, day);
        startActivity(i);
    }

    private void confirmClose() {
        if (current == null) return;
        int live = current.live();
        String message = live > 0
                ? "This batch still has " + Fmt.count(live) + " live birds. Close it anyway? "
                  + "You cannot add daily logs to a closed batch."
                : "All birds are accounted for. Close this batch? You cannot add daily logs afterwards.";
        new AlertDialog.Builder(this)
                .setTitle("Close " + current.batch.batchCode + "?")
                .setMessage(message)
                .setPositiveButton("Close batch", (d, w) -> closeBatch())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void closeBatch() {
        AppExecutors.io(() -> {
            Batch b = db.batchDao().byId(batchId);
            if (b != null && Batch.ACTIVE.equals(b.status)) {
                b.status = Batch.CLOSED;
                b.closeDate = Dates.today();
                db.batchDao().update(b);
            }
            ui(() -> {
                toast("Batch closed");
                load();
            });
        });
    }
}
