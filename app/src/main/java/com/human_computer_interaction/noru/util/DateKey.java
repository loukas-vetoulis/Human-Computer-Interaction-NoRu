package com.human_computer_interaction.noru.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateKey {

    private static final SimpleDateFormat FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private DateKey() {
    }

    public static String today() {
        return FORMAT.format(new Date());
    }

    public static String yesterday() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -1);
        return FORMAT.format(cal.getTime());
    }

    public static String forTimestamp(long millis) {
        return FORMAT.format(new Date(millis));
    }
}
