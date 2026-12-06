package com.poultrykhata.app.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.poultrykhata.app.R;
import com.poultrykhata.app.data.Batch;
import com.poultrykhata.app.data.Shed;
import com.poultrykhata.app.util.AfterTextChanged;
import com.poultrykhata.app.util.AppExecutors;
import com.poultrykhata.app.util.Dates;
import com.poultrykhata.app.util.Fmt;

import java.util.ArrayList;
import java.util.List;

public class NewBatchActivity extends BaseActivity {
    private TextInputLayout layoutCode, layoutChicks, layoutCost, layoutBreed;
    private TextInputEditText etCode, etChicks, etCost, etBreed, etSupplier, etNotes;
    private Spinner spinnerShed;
    private TextView tvShedHint, tvChickCost;
    private Button btnStartDate, btnSave;

    private final List<Shed> freeSheds = new ArrayList<>();
    private long startDay = Dates.today();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireLogin()) return;

        setContentView(R.layout.activity_new_batch);
        setupTitle("New batch", true);

        layoutCode = findViewById(R.id.layoutCode);
        layoutChicks = findViewById(R.id.layoutChicks);
        layoutCost = findViewById(R.id.layoutCost);
        layoutBreed = findViewById(R.id.layoutBreed);
        etCode = findViewById(R.id.etCode);
        etChicks = findViewById(R.id.etChicks);
        etCost = findViewById(R.id.etCost);
        etBreed = findViewById(R.id.etBreed);
        etSupplier = findViewById(R.id.etSupplier);
        etNotes = findViewById(R.id.etNotes);
        spinnerShed = findViewById(R.id.spinnerShed);
        tvShedHint = findViewById(R.id.tvShedHint);
        tvChickCost = findViewById(R.id.tvChickCost);
        btnStartDate = findViewById(R.id.btnStartDate);
        btnSave = findViewById(R.id.btnSave);

        btnStartDate.setText(Dates.format(startDay));
        btnStartDate.setOnClickListener(v -> Dates.pick(this, startDay, null, Dates.today(), picked -> {
            startDay = picked;
            btnStartDate.setText(Dates.format(startDay));
        }));

        Runnable updateCost = this::updateChickCost;
        etChicks.addTextChangedListener(new AfterTextChanged(updateCost));
        etCost.addTextChangedListener(new AfterTextChanged(updateCost));
        updateChickCost();

        btnSave.setOnClickListener(v -> save());
        btnSave.setEnabled(false);
        loadFormData();
    }

    /** Suggests the next batch code and lists the sheds that are free. */
    private void loadFormData() {
        final long farmId = session.farmId();
        AppExecutors.io(() -> {
            int existing = db.batchDao().countForFarm(farmId);
            // If that code is taken (for example a batch was numbered by hand), keep counting.
            int n = existing + 1;
            while (db.batchDao().countByCode("B-" + n) > 0) {
                n++;
            }
            final String suggested = "B-" + n;
            List<Shed> sheds = db.shedDao().freeSheds(farmId);
            ui(() -> {
                etCode.setText(suggested);
                freeSheds.clear();
                freeSheds.addAll(sheds);
                List<String> names = new ArrayList<>();
                for (Shed s : freeSheds) {
                    names.add(s.shedName);
                }
                ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names);
                spinnerShed.setAdapter(a);
                if (freeSheds.isEmpty()) {
                    tvShedHint.setText("Every shed already has an active batch. Close a batch first.");
                    tvShedHint.setTextColor(getColor(R.color.pk_danger));
                    btnSave.setEnabled(false);
                } else {
                    btnSave.setEnabled(true);
                }
            });
        });
    }

    private void updateChickCost() {
        Integer chicks = Fmt.intOr(text(etChicks), 0);
        Double cost = Fmt.doubleOr(text(etCost), 0);
        if (chicks == null || cost == null || chicks <= 0 || cost <= 0) {
            tvChickCost.setText("Chick cost: enter chick count and cost per chick");
            return;
        }
        long total = Fmt.takaToPoisha(cost) * chicks;
        tvChickCost.setText("Chick cost: " + Fmt.money(total) + "  (" + Fmt.count(chicks) + " x "
                + Fmt.money(Fmt.takaToPoisha(cost)) + ")");
    }

    private void save() {
        layoutCode.setError(null);
        layoutChicks.setError(null);
        layoutCost.setError(null);
        layoutBreed.setError(null);

        final String code = text(etCode).toUpperCase(java.util.Locale.ROOT);
        final Integer chicks = Fmt.intOr(text(etChicks), -1);
        final Double cost = Fmt.doubleOr(text(etCost), -1);
        final String breed = text(etBreed);

        boolean ok = true;
        if (code.isEmpty()) {
            layoutCode.setError("Enter a batch code");
            ok = false;
        }
        if (chicks == null || chicks < 1 || chicks > 1_000_000) {
            layoutChicks.setError("Enter how many chicks were placed");
            ok = false;
        }
        if (cost == null || cost <= 0) {
            layoutCost.setError("Enter the cost of one chick");
            ok = false;
        }
        if (breed.isEmpty()) {
            layoutBreed.setError("Enter the breed");
            ok = false;
        }
        if (freeSheds.isEmpty() || spinnerShed.getSelectedItemPosition() < 0) {
            toast("No free shed to put this batch in");
            ok = false;
        }
        if (startDay > Dates.today()) {
            toast("Start date cannot be in the future");
            ok = false;
        }
        if (!ok) return;

        final Shed shed = freeSheds.get(spinnerShed.getSelectedItemPosition());
        final String supplier = text(etSupplier);
        final String notes = text(etNotes);
        btnSave.setEnabled(false);

        AppExecutors.io(() -> {
            boolean saved = db.runInTransaction(() -> {
                if (db.batchDao().countByCode(code) > 0) {
                    return false;
                }
                Batch b = new Batch();
                b.shedId = shed.shedId;
                b.batchCode = code;
                b.startDate = startDay;
                b.chickCount = chicks;
                b.breed = breed;
                b.costPerChick = Fmt.takaToPoisha(cost);
                b.chickSupplier = supplier;
                b.status = Batch.ACTIVE;
                b.closeDate = null;
                b.notes = notes;
                db.batchDao().insert(b);
                return true;
            });
            ui(() -> {
                if (saved) {
                    toast("Batch " + code + " started");
                    finish();
                } else {
                    btnSave.setEnabled(true);
                    layoutCode.setError("This batch code is already used");
                }
            });
        });
    }
}
