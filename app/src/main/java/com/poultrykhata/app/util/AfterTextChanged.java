package com.poultrykhata.app.util;

import android.text.Editable;
import android.text.TextWatcher;

/** A TextWatcher that only cares about "the text changed". */
public class AfterTextChanged implements TextWatcher {
    private final Runnable action;

    public AfterTextChanged(Runnable action) {
        this.action = action;
    }

    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

    @Override public void afterTextChanged(Editable s) {
        action.run();
    }
}
