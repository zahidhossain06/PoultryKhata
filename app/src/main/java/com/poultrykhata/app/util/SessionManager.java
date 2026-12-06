package com.poultrykhata.app.util;

import android.content.Context;
import android.content.SharedPreferences;

/** Remembers who is signed in, so the app opens straight to the dashboard next time. */
public class SessionManager {
    private static final String FILE = "pk_session";
    private static final String USER_ID = "user_id";
    private static final String FARM_ID = "farm_id";
    private static final String FARM_NAME = "farm_name";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public void save(long userId, long farmId, String farmName) {
        prefs.edit().putLong(USER_ID, userId).putLong(FARM_ID, farmId).putString(FARM_NAME, farmName).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getLong(USER_ID, -1) > 0 && prefs.getLong(FARM_ID, -1) > 0;
    }

    public long farmId() { return prefs.getLong(FARM_ID, -1); }

    public String farmName() { return prefs.getString(FARM_NAME, ""); }

    public void clear() { prefs.edit().clear().apply(); }
}
