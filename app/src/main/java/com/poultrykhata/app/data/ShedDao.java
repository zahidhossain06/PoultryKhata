package com.poultrykhata.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ShedDao {
    @Insert
    long insert(Shed shed);

    /** Sheds that can take a new batch: active and with no ACTIVE batch in them. */
    @Query("SELECT * FROM shed WHERE farm_id = :farmId AND is_active = 1 "
            + "AND shed_id NOT IN (SELECT shed_id FROM batch WHERE status = 'ACTIVE') "
            + "ORDER BY shed_name")
    List<Shed> freeSheds(long farmId);
}
