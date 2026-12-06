package com.poultrykhata.app.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.poultrykhata.app.data.AppDatabase;
import com.poultrykhata.app.util.SessionManager;

/** Shared setup: database, session, back arrow and "run this on the screen thread". */
public abstract class BaseActivity extends AppCompatActivity {
    protected SessionManager session;
    protected AppDatabase db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        db = AppDatabase.get(this);
    }

    /** Screens that need a signed-in user call this first. False means we are leaving. */
    protected boolean requireLogin() {
        if (!session.isLoggedIn()) {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
            return false;
        }
        return true;
    }

    protected void setupTitle(String title, boolean back) {
        setTitle(title);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayHomeAsUpEnabled(back);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /** Runs on the main thread, unless the screen is already gone. */
    protected void ui(Runnable r) {
        runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                r.run();
            }
        });
    }

    protected void toast(String message) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show();
    }

    protected static String text(android.widget.EditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }
}
