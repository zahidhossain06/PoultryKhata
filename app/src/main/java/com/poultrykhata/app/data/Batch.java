package com.poultrykhata.app.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "batch",
        foreignKeys = @ForeignKey(
                entity = Shed.class,
                parentColumns = "shed_id",
                childColumns = "shed_id",
                onDelete = ForeignKey.RESTRICT),
        indices = {
                @Index(value = {"batch_code"}, unique = true),
                @Index(value = {"shed_id"})
        })
public class Batch {
    public static final String ACTIVE = "ACTIVE";
    public static final String CLOSED = "CLOSED";

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "batch_id")
    public long batchId;

    @ColumnInfo(name = "shed_id")
    public long shedId;

    @ColumnInfo(name = "batch_code")
    public String batchCode;

    /** Epoch day of Day 1 (the placement day). */
    @ColumnInfo(name = "start_date")
    public long startDate;

    @ColumnInfo(name = "chick_count")
    public int chickCount;

    public String breed;

    /** Money is stored as whole poisha (1/100 of a taka, INTEGER) so there is no float rounding. */
    @ColumnInfo(name = "cost_per_chick")
    public long costPerChick;

    @ColumnInfo(name = "chick_supplier")
    public String chickSupplier;

    public String status;

    /** Epoch day, null while the batch is active. */
    @ColumnInfo(name = "close_date")
    public Long closeDate;

    public String notes;
}
