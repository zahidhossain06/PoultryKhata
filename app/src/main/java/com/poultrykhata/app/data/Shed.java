package com.poultrykhata.app.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "shed",
        foreignKeys = @ForeignKey(
                entity = FarmProfile.class,
                parentColumns = "farm_id",
                childColumns = "farm_id",
                onDelete = ForeignKey.RESTRICT),
        indices = {@Index(value = {"farm_id"})})
public class Shed {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "shed_id")
    public long shedId;

    @ColumnInfo(name = "farm_id")
    public long farmId;

    @ColumnInfo(name = "shed_name")
    public String shedName;

    /** Birds the shed can hold. 0 = not set yet (editable in a later milestone). */
    public int capacity;

    @ColumnInfo(name = "is_active")
    public boolean isActive;
}
