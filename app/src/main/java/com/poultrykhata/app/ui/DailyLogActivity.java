package com.poultrykhata.app.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.poultrykhata.app.R;
import com.poultrykhata.app.data.Batch;
import com.poultrykhata.app.data.BatchSummary;
import com.poultrykhata.app.data.DailyLog;
import com.poultrykhata.app.util.AfterTextChanged;
import com.poultrykhata.app.util.AppExecutors;
import com.poultrykhata.app.util.Dates;
import com.poultrykhata.app.util.Fmt;

/**
 * Records one day for one batch: deaths, culls, feed, water, weight.
 * Saving the same day again edits it (one log per batch per day).
 * The live bird count is calculated and shown before you save.
 */
public class DailyLogActivity extends BaseActivity {
    public static final String EXTRA_BATCH_ID = "batch_id";
    public static final String EXTRA_DAY = "day";

    private long batchId;
    private long day;

    /** Live birds if THIS day's saved numbers were removed. The preview works from this. */
    private int baseLive;
    private BatchSummary summary;
    private boolean loaded = false;

    private TextView tvBatchInfo, tvLivePreview;
    private Button btnDate, btnSave;
    private TextInputLayout layoutMortality, layoutCulling, layoutFeed, layoutWater, layoutWeight;
    private TextInputEditText etMortality, etCulling, etFeed, etWater, etWeight, etRemarks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireLogin()) return;

        batchId = getIntent().getLongExtra(EXTRA_BATCH_ID, -1);
        day = getIntent().getLongExtra(EXTRA_DAY, Dates.today());
        if (batchId < 0) {
            finish();
            return;
        }

        setContentView(R.layout.activity_daily_log);
        setupTitle("Daily log", true);

        tvBatchInfo = findViewById(R.id.tvBatchInfo);
        tvLivePreview = findViewById(R.id.tvLivePreview);
        btnDate = findViewById(R.id.btnDate);
        btnSave = findViewById(R.id.btnSave);
        layoutMortality = findViewById(R.id.layoutMortality);
        layoutCulling = findViewById(R.id.layoutCulling);
        layoutFeed = findViewById(R.id.layoutFeed);
        layoutWater = findViewById(R.id.layoutWater);
        layoutWeight = findViewById(R.id.layoutWeight);
        etMortality = findViewById(R.id.etMortality);
        etCulling = findViewById(R.id.etCulling);
        etFeed = findViewById(R.id.etFeed);
        etWater = findViewById(R.id.etWater);
        etWeight = findViewById(R.id.etWeight);
        etRemarks = findViewById(R.id.etRemarks);

        Runnable preview = this::updatePreview;
        etMortality.addTextChangedListener(new AfterTextChanged(preview));
        etCulling.addTextChangedListener(new AfterTextChanged(preview));

        btnDate.setText(Dates.format(day));
        btnDate.setOnClickListener(v -> {
            Long min = summary == null ? null : summary.batch.startDate;
            Dates.pick(this, day, min, Dates.today(), picked -> {
                day = picked;
                btnDate.setText(Dates.format(day));
                loadForDay();
            });
        });
        btnSave.setOnClickListener(v -> save());
        btnSave.setEnabled(false);

        loadForDay();
    }

    /** Loads the batch totals and, if this day was already logged, fills the form with it. */
    private void loadForDay() {
        loaded = false;
        btnSave.setEnabled(false);
        final long dayToLoad = day;
        AppExecutors.io(() -> {
            BatchSummary s = db.batchDao().summaryById(batchId);
            DailyLog existing = db.dailyLogDao().find(batchId, dayToLoad);
            ui(() -> {
                if (dayToLoad != day) return; // the user picked another date meanwhile
                if (s == null) {
                    finish();
                    return;
                }
                summary = s;
                int already = existing == null ? 0 : existing.mortality + existing.culling;
                baseLive = s.live() + already;

                tvBatchInfo.setText(s.batch.batchCode + " · " + s.shedName + " · Day "
                        + Dates.dayNo(s.batch.startDate, day));
                setTitle(existing == null ? "Daily log" : "Edit daily log");

                if (existing != null) {
                    etMortality.setText(String.valueOf(existing.mortality));
                    etCulling.setText(String.valueOf(existing.culling));
                    etFeed.setText(Fmt.plain(existing.feedKg));
                    etWater.setText(Fmt.plain(existing.waterLitre));
                    etWeight.setText(existing.avgWeightG > 0 ? Fmt.plain(existing.avgWeightG) : "");
                    etRemarks.setText(existing.remarks == null ? "" : existing.remarks);
                } else {
                    etMortality.setText("");
                    etCulling.setText("");
                    etFeed.setText("");
                    etWater.setText("");
                    etWeight.setText("");
                    etRemarks.setText("");
                }

                loaded = true;
                btnSave.setEnabled(s.isActive());
                if (!s.isActive()) {
                    toast("This batch is closed. Logs cannot be changed.");
                }
                updatePreview();
            });
        });
    }

    private void updatePreview() {
        if (!loaded) {
            tvLivePreview.setText("Loading...");
            return;
        }
        Integer dead = Fmt.intOr(text(etMortality), 0);
        Integer culled = Fmt.intOr(text(etCulling), 0);
        if (dead == null || culled == null) {
            tvLivePreview.setText("Enter whole numbers for deaths and culls");
            tvLivePreview.setTextColor(Color.parseColor("#B91C1C"));
            return;
        }
        int after = baseLive - dead - culled;
        tvLivePreview.setText("Live birds: " + Fmt.count(baseLive) + " before this day, "
                + Fmt.count(after) + " after");
        tvLivePreview.setTextColor(after < 0 ? Color.parseColor("#B91C1C") : Color.parseColor("#111827"));
    }

    private void save() {
        layoutMortality.setError(null);
        layoutCulling.setError(null);
        layoutFeed.setError(null);
        layoutWater.setError(null);
        layoutWeight.setError(null);
        if (!loaded || summary == null) return;

        final Integer dead = Fmt.intOr(text(etMortality), 0);
        final Integer culled = Fmt.intOr(text(etCulling), 0);
        final Double feed = Fmt.doubleOr(text(etFeed), 0);
        final Double water = Fmt.doubleOr(text(etWater), 0);
        final Double weight = Fmt.doubleOr(text(etWeight), 0);
        final String remarks = text(etRemarks);

        boolean ok = true;
        if (dead == null || dead < 0) {
            layoutMortality.setError("Enter 0 or more");
            ok = false;
        }
        if (culled == null || culled < 0) {
            layoutCulling.setError("Enter 0 or more");
            ok = false;
        }
        if (feed == null || feed < 0 || feed > 100000) {
            layoutFeed.setError("Enter the feed in kg");
            ok = false;
        }
        if (water == null || water < 0 || water > 1000000) {
            layoutWater.setError("Enter the water in litres");
            ok = false;
        }
        if (weight == null || weight < 0 || weight > 10000) {
            layoutWeight.setError("Enter grams, up to 10000");
            ok = false;
        }
        if (ok && dead + culled > baseLive) {
            layoutMortality.setError("More birds than are alive (" + Fmt.count(baseLive) + ")");
            ok = false;
        }
        if (day < summary.batch.startDate) {
            toast("The date is before this batch started");
            ok = false;
        }
        if (day > Dates.today()) {
            toast("The date cannot be in the future");
            ok = false;
        }
        if (!ok) return;

        btnSave.setEnabled(false);
        final long saveDay = day;
        final int dayNo = Dates.dayNo(summary.batch.startDate, saveDay);

        AppExecutors.io(() -> {
            String result = db.runInTransaction(() -> {
                // Re-check inside the transaction so two quick saves cannot push the count below zero.
                Batch b = db.batchDao().byId(batchId);
                if (b == null || !Batch.ACTIVE.equals(b.status)) {
                    return "This batch is closed.";
                }
                BatchSummary fresh = db.batchDao().summaryById(batchId);
                DailyLog existing = db.dailyLogDao().find(batchId, saveDay);
                int already = existing == null ? 0 : existing.mortality + existing.culling;
                if (dead + culled > fresh.live() + already) {
                    return "More birds than are alive.";
                }

                DailyLog log = existing == null ? new DailyLog() : existing;
                log.batchId = batchId;
                log.logDate = saveDay;
                log.dayNo = dayNo;
                log.mortality = dead;
                log.culling = culled;
                log.feedKg = feed;
                log.waterLitre = water;
                log.avgWeightG = weight;
                log.remarks = remarks;
                if (existing == null) {
                    db.dailyLogDao().insert(log);
                } else {
                    db.dailyLogDao().update(log);
                }
                return null;
            });

            ui(() -> {
                if (result == null) {
                    toast("Log saved");
                    finish();
                } else {
                    btnSave.setEnabled(true);
                    layoutMortality.setError(result);
                    loadForDay();
                }
            });
        });
    }
}
