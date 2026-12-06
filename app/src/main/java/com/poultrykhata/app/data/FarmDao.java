package com.poultrykhata.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface FarmDao {
    @Insert
    long insert(FarmProfile farm);

    @Query("SELECT * FROM farm_profile WHERE farm_id = :farmId LIMIT 1")
    FarmProfile byId(long farmId);
}
