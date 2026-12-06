package com.poultrykhata.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface DailyLogDao {
    @Insert
    long insert(DailyLog log);

    @Update
    void update(DailyLog log);

    @Query("SELECT * FROM daily_log WHERE batch_id = :batchId AND log_date = :day LIMIT 1")
    DailyLog find(long batchId, long day);

    @Query("SELECT * FROM daily_log WHERE batch_id = :batchId ORDER BY log_date DESC LIMIT :limit")
    List<DailyLog> recent(long batchId, int limit);

    /** Deaths recorded on one day across all batches of the farm (dashboard tile). */
    @Query("SELECT COALESCE(SUM(d.mortality), 0) FROM daily_log d "
            + "JOIN batch b ON b.batch_id = d.batch_id "
            + "JOIN shed sh ON sh.shed_id = b.shed_id "
            + "WHERE sh.farm_id = :farmId AND d.log_date = :day")
    int mortalityOn(long farmId, long day);
}
