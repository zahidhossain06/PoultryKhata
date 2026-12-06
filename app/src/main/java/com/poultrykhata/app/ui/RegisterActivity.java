package com.poultrykhata.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.poultrykhata.app.R;
import com.poultrykhata.app.data.AppUser;
import com.poultrykhata.app.data.FarmProfile;
import com.poultrykhata.app.data.Shed;
import com.poultrykhata.app.util.AppExecutors;
import com.poultrykhata.app.util.Fmt;
import com.poultrykhata.app.util.PasswordUtil;

public class RegisterActivity extends BaseActivity {
    private static final int MAX_SHEDS = 20;

    private TextInputLayout layoutFarmName, layoutOwner, layoutPhone, layoutSheds, layoutPassword, layoutConfirm;
    private TextInputEditText etFarmName, etOwner, etPhone, etAddress, etSheds, etPassword, etConfirm;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        setupTitle("Create farm account", true);

        layoutFarmName = findViewById(R.id.layoutFarmName);
        layoutOwner = findViewById(R.id.layoutOwner);
        layoutPhone = findViewById(R.id.layoutPhone);
        layoutSheds = findViewById(R.id.layoutSheds);
        layoutPassword = findViewById(R.id.layoutPassword);
        layoutConfirm = findViewById(R.id.layoutConfirm);
        etFarmName = findViewById(R.id.etFarmName);
        etOwner = findViewById(R.id.etOwner);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        etSheds = findViewById(R.id.etSheds);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> register());
    }

    private void register() {
        layoutFarmName.setError(null);
        layoutOwner.setError(null);
        layoutPhone.setError(null);
        layoutSheds.setError(null);
        layoutPassword.setError(null);
        layoutConfirm.setError(null);

        final String farmName = text(etFarmName);
        final String owner = text(etOwner);
        final String phone = Fmt.phone(text(etPhone));
        final String address = text(etAddress);
        final Integer sheds = Fmt.intOr(text(etSheds), -1);
        final String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        final String confirm = etConfirm.getText() == null ? "" : etConfirm.getText().toString();

        boolean ok = true;
        if (farmName.isEmpty()) {
            layoutFarmName.setError("Enter the farm name");
            ok = false;
        }
        if (owner.isEmpty()) {
            layoutOwner.setError("Enter the owner's name");
            ok = false;
        }
        if (!Fmt.validPhone(phone)) {
            layoutPhone.setError("Enter a phone number with 10 to 15 digits");
            ok = false;
        }
        if (sheds == null || sheds < 1 || sheds > MAX_SHEDS) {
            layoutSheds.setError("Enter a number from 1 to " + MAX_SHEDS);
            ok = false;
        }
        if (password.length() < 6) {
            layoutPassword.setError("Use at least 6 characters");
            ok = false;
        }
        if (!password.equals(confirm)) {
            layoutConfirm.setError("Passwords do not match");
            ok = false;
        }
        if (!ok) return;

        btnRegister.setEnabled(false);
        AppExecutors.io(() -> {
            // Farm, owner and sheds are saved together or not at all.
            long[] result = db.runInTransaction(() -> {
                if (db.userDao().findByPhone(phone) != null) {
                    return new long[]{-1, -1};
                }
                long now = System.currentTimeMillis();

                FarmProfile farm = new FarmProfile();
                farm.farmName = farmName;
                farm.ownerName = owner;
                farm.phone = phone;
                farm.address = address;
                farm.shedCount = sheds;
                farm.createdAt = now;
                long farmId = db.farmDao().insert(farm);

                String salt = PasswordUtil.newSalt();
                AppUser user = new AppUser();
                user.farmId = farmId;
                user.name = owner;
                user.phone = phone;
                user.salt = salt;
                user.passwordHash = PasswordUtil.hash(password, salt);
                user.role = "OWNER";
                user.lastLogin = now;
                long userId = db.userDao().insert(user);

                for (int i = 1; i <= sheds; i++) {
                    Shed shed = new Shed();
                    shed.farmId = farmId;
                    shed.shedName = "Shed " + i;
                    shed.capacity = 0;
                    shed.isActive = true;
                    db.shedDao().insert(shed);
                }
                return new long[]{userId, farmId};
            });

            ui(() -> {
                btnRegister.setEnabled(true);
                if (result[0] < 0) {
                    layoutPhone.setError("This phone number already has an account. Sign in instead.");
                    return;
                }
                session.save(result[0], result[1], farmName);
                Intent i = new Intent(this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            });
        });
    }
}
