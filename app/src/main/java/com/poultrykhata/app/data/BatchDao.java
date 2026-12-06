package com.poultrykhata.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BatchDao {
    String SUMMARY = "SELECT b.*, sh.shed_name AS shed_name, "
            + "(SELECT COALESCE(SUM(d.mortality), 0) FROM daily_log d WHERE d.batch_id = b.batch_id) AS dead, "
            + "(SELECT COALESCE(SUM(d.culling), 0) FROM daily_log d WHERE d.batch_id = b.batch_id) AS culled, "
            + "(SELECT COALESCE(SUM(d.feed_kg), 0) FROM daily_log d WHERE d.batch_id = b.batch_id) AS feed_kg_total, "
            + "COALESCE((SELECT d.avg_weight_g FROM daily_log d WHERE d.batch_id = b.batch_id "
            + "AND d.avg_weight_g > 0 ORDER BY d.log_date DESC LIMIT 1), 0) AS latest_weight "
            + "FROM batch b JOIN shed sh ON sh.shed_id = b.shed_id ";

    @Insert
    long insert(Batch batch);

    @Update
    void update(Batch batch);

    @Query("SELECT COUNT(*) FROM batch WHERE batch_code = :code")
    int countByCode(String code);

    @Query("SELECT COUNT(*) FROM batch b JOIN shed sh ON sh.shed_id = b.shed_id WHERE sh.farm_id = :farmId")
    int countForFarm(long farmId);

    @Query(SUMMARY + "WHERE sh.farm_id = :farmId AND b.status = :status ORDER BY b.start_date DESC")
    List<BatchSummary> summaries(long farmId, String status);

    @Query(SUMMARY + "WHERE b.batch_id = :batchId LIMIT 1")
    BatchSummary summaryById(long batchId);

    @Query("SELECT * FROM batch WHERE batch_id = :batchId LIMIT 1")
    Batch byId(long batchId);
}
