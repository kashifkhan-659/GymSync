package com.gymsync.ui;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Display formats (BR-18): money as "Rs 4,000", dates as yyyy-MM-dd.
 */
public final class Format {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DecimalFormatSymbols US = DecimalFormatSymbols.getInstance(Locale.US);

    private Format() {
    }

    public static String money(double amount) {
        return "Rs " + new DecimalFormat("#,##0", US).format(amount);
    }

    public static String date(LocalDate date) {
        return date == null ? "-" : date.toString();
    }

    public static String dateTime(LocalDateTime time) {
        return time == null ? "-" : time.format(DATE_TIME);
    }

    /** Grouped, at most one decimal: 3,200 or 85.5. */
    public static String number(double value) {
        return new DecimalFormat("#,##0.#", US).format(value);
    }
}
