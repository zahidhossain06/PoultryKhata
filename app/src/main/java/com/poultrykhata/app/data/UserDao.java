package com.poultrykhata.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface UserDao {
    @Insert
    long insert(AppUser user);

    @Query("SELECT * FROM app_user WHERE phone = :phone LIMIT 1")
    AppUser findByPhone(String phone);

    @Query("UPDATE app_user SET last_login = :time WHERE user_id = :userId")
    void updateLastLogin(long userId, long time);
}
