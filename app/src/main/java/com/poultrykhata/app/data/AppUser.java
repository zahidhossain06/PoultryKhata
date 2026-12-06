package com.poultrykhata.app.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "app_user",
        foreignKeys = @ForeignKey(
                entity = FarmProfile.class,
                parentColumns = "farm_id",
                childColumns = "farm_id",
                onDelete = ForeignKey.RESTRICT),
        indices = {
                @Index(value = {"phone"}, unique = true),
                @Index(value = {"farm_id"})
        })
public class AppUser {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "user_id")
    public long userId;

    @ColumnInfo(name = "farm_id")
    public long farmId;

    public String name;
    public String phone;

    @ColumnInfo(name = "password_hash")
    public String passwordHash;

    public String salt;

    /** OWNER or MANAGER. Only OWNER is created in milestone 2. */
    public String role;

    @ColumnInfo(name = "last_login")
    public long lastLogin;
}
