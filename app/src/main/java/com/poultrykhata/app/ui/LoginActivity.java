package com.poultrykhata.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.poultrykhata.app.R;
import com.poultrykhata.app.data.AppUser;
import com.poultrykhata.app.data.FarmProfile;
import com.poultrykhata.app.util.AppExecutors;
import com.poultrykhata.app.util.Fmt;
import com.poultrykhata.app.util.PasswordUtil;

public class LoginActivity extends BaseActivity {
    private TextInputLayout layoutPhone, layoutPassword;
    private TextInputEditText etPhone, etPassword;
    private Button btnSignIn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Already signed in on this phone: go straight to the dashboard.
        if (session.isLoggedIn()) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_login);
        setupTitle("Sign in", false);

        layoutPhone = findViewById(R.id.layoutPhone);
        layoutPassword = findViewById(R.id.layoutPassword);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btnSignIn = findViewById(R.id.btnSignIn);

        btnSignIn.setOnClickListener(v -> signIn());
        findViewById(R.id.btnCreateAccount).setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void signIn() {
        layoutPhone.setError(null);
        layoutPassword.setError(null);

        String phone = Fmt.phone(text(etPhone));
        // Passwords are compared exactly as typed, so they are not trimmed.
        final String password = etPassword.getText() == null ? "" : etPassword.getText().toString();

        if (!Fmt.validPhone(phone)) {
            layoutPhone.setError("Enter your phone number (10 to 15 digits)");
            return;
        }
        if (password.isEmpty()) {
            layoutPassword.setError("Enter your password");
            return;
        }

        btnSignIn.setEnabled(false);
        AppExecutors.io(() -> {
            AppUser user = db.userDao().findByPhone(phone);
            boolean ok = user != null && PasswordUtil.verify(password, user.salt, user.passwordHash);
            FarmProfile farm = null;
            if (ok) {
                farm = db.farmDao().byId(user.farmId);
                db.userDao().updateLastLogin(user.userId, System.currentTimeMillis());
            }
            final FarmProfile farmFinal = farm;
            ui(() -> {
                btnSignIn.setEnabled(true);
                if (ok && farmFinal != null) {
                    session.save(user.userId, farmFinal.farmId, farmFinal.farmName);
                    openMain();
                } else {
                    // One message for both cases, so nobody can probe which phones are registered.
                    layoutPassword.setError("Wrong phone number or password");
                }
            });
        });
    }

    private void openMain() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
