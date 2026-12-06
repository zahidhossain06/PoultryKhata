package com.poultrykhata.app.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** One row per device: the farm that owns this data. */
@Entity(tableName = "farm_profile")
public class FarmProfile {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "farm_id")
    public long farmId;

    @ColumnInfo(name = "farm_name")
    public String farmName;

    @ColumnInfo(name = "owner_name")
    public String ownerName;

    public String phone;
    public String address;

    @ColumnInfo(name = "shed_count")
    public int shedCount;

    @ColumnInfo(name = "created_at")
    public long createdAt;
}
