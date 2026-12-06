package com.poultrykhata.app.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** One row per batch per day (unique index), so saving a day twice edits it. */
@Entity(
        tableName = "daily_log",
        foreignKeys = @ForeignKey(
                entity = Batch.class,
                parentColumns = "batch_id",
                childColumns = "batch_id",
                onDelete = ForeignKey.RESTRICT),
        indices = {
                @Index(value = {"batch_id", "log_date"}, unique = true)
        })
public class DailyLog {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "log_id")
    public long logId;

    @ColumnInfo(name = "batch_id")
    public long batchId;

    /** Epoch day. */
    @ColumnInfo(name = "log_date")
    public long logDate;

    /** log_date - batch.start_date + 1, kept so the list can show "Day 17" without a join. */
    @ColumnInfo(name = "day_no")
    public int dayNo;

    public int mortality;
    public int culling;

    @ColumnInfo(name = "feed_kg")
    public double feedKg;

    @ColumnInfo(name = "water_litre")
    public double waterLitre;

    /** 0 = not weighed that day. */
    @ColumnInfo(name = "avg_weight_g")
    public double avgWeightG;

    public String remarks;
}
