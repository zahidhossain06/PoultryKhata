package com.poultrykhata.app.util;

import android.app.DatePickerDialog;
import android.content.Context;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

/** Dates are stored as epoch days (a plain integer) and shown as "17 Nov 2026". */
public final class Dates {
    private static final DateTimeFormatter SHOW = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private Dates() {}

    public static long today() {
        return LocalDate.now().toEpochDay();
    }

    public static String format(long epochDay) {
        return LocalDate.ofEpochDay(epochDay).format(SHOW);
    }

    private static long millis(long epochDay) {
        return LocalDate.ofEpochDay(epochDay).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /** Batch day number: Day 1 is the placement day. */
    public static int dayNo(long startDay, long day) {
        return (int) (day - startDay) + 1;
    }

    /** Opens a date picker limited to [minDay, maxDay]. minDay may be null for no lower limit. */
    public static void pick(Context context, long current, Long minDay, long maxDay, Consumer<Long> onPicked) {
        LocalDate d = LocalDate.ofEpochDay(current);
        DatePickerDialog dialog = new DatePickerDialog(
                context,
                (view, year, month, dayOfMonth) -> onPicked.accept(LocalDate.of(year, month + 1, dayOfMonth).toEpochDay()),
                d.getYear(), d.getMonthValue() - 1, d.getDayOfMonth());
        dialog.getDatePicker().setMaxDate(millis(maxDay));
        if (minDay != null) {
            dialog.getDatePicker().setMinDate(millis(minDay));
        }
        dialog.show();
    }
}
