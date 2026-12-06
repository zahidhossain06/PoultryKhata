package com.poultrykhata.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.poultrykhata.app.R;
import com.poultrykhata.app.data.BatchSummary;
import com.poultrykhata.app.util.AppExecutors;
import com.poultrykhata.app.util.Dates;
import com.poultrykhata.app.util.Fmt;

import java.util.List;

/** Home screen: three live numbers and the way into batches. */
public class MainActivity extends BaseActivity {
    private TextView tvLive, tvActiveBatches, tvTodayMortality;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireLogin()) return;

        setContentView(R.layout.activity_main);
        setupTitle("Home", false);

        ((TextView) findViewById(R.id.tvFarmName)).setText(session.farmName());
        ((TextView) findViewById(R.id.tvDate)).setText(Dates.format(Dates.today()));
        tvLive = findViewById(R.id.tvLive);
        tvActiveBatches = findViewById(R.id.tvActiveBatches);
        tvTodayMortality = findViewById(R.id.tvTodayMortality);

        findViewById(R.id.btnBatches).setOnClickListener(
                v -> startActivity(new Intent(this, BatchListActivity.class)));
        findViewById(R.id.btnNewBatch).setOnClickListener(
                v -> startActivity(new Intent(this, NewBatchActivity.class)));
        findViewById(R.id.btnSignOut).setOnClickListener(v -> confirmSignOut());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session.isLoggedIn()) {
            loadNumbers();
        }
    }

    /** Live birds, active batches and today's deaths, worked out from the logs each time. */
    private void loadNumbers() {
        final long farmId = session.farmId();
        AppExecutors.io(() -> {
            List<BatchSummary> active = db.batchDao().summaries(farmId, "ACTIVE");
            int live = 0;
            for (BatchSummary s : active) {
                live += s.live();
            }
            int todayDead = db.dailyLogDao().mortalityOn(farmId, Dates.today());
            final int liveFinal = live;
            ui(() -> {
                tvLive.setText(Fmt.count(liveFinal));
                tvActiveBatches.setText(String.valueOf(active.size()));
                tvTodayMortality.setText(String.valueOf(todayDead));
            });
        });
    }

    private void confirmSignOut() {
        new AlertDialog.Builder(this)
                .setTitle("Sign out?")
                .setMessage("Your data stays on this phone. You can sign in again any time.")
                .setPositiveButton("Sign out", (d, w) -> {
                    session.clear();
                    Intent i = new Intent(this, LoginActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
