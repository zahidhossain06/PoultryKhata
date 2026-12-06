package com.poultrykhata.app.data;

import androidx.room.ColumnInfo;
import androidx.room.Embedded;

/**
 * A batch plus the totals worked out from its daily logs.
 * Live birds and mortality are calculated here, never stored, so they cannot drift.
 */
public class BatchSummary {
    @Embedded
    public Batch batch;

    @ColumnInfo(name = "shed_name")
    public String shedName;

    @ColumnInfo(name = "dead")
    public int dead;

    @ColumnInfo(name = "culled")
    public int culled;

    @ColumnInfo(name = "feed_kg_total")
    public double feedKgTotal;

    @ColumnInfo(name = "latest_weight")
    public double latestWeight;

    /** chick_count - dead - culled. Sold birds will be subtracted once Sales is built. */
    public int live() {
        return batch.chickCount - dead - culled;
    }

    /** Cumulative mortality as a percentage of birds placed. */
    public double mortalityPct() {
        if (batch.chickCount <= 0) return 0;
        return dead * 100.0 / batch.chickCount;
    }

    public boolean isActive() {
        return Batch.ACTIVE.equals(batch.status);
    }
}
