package com.poultrykhata.app.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {FarmProfile.class, AppUser.class, Shed.class, Batch.class, DailyLog.class},
        version = 1,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract FarmDao farmDao();
    public abstract UserDao userDao();
    public abstract ShedDao shedDao();
    public abstract BatchDao batchDao();
    public abstract DailyLogDao dailyLogDao();

    private static volatile AppDatabase instance;

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(), AppDatabase.class, "poultrykhata.db").build();
                }
            }
        }
        return instance;
    }
}
