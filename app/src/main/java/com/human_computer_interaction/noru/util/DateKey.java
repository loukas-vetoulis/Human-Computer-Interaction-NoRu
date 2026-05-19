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

    public static int daysBetween(String fromIso, String toIso) {
        if (fromIso == null || toIso == null) return 0;
        try {
            Date from = FORMAT.parse(fromIso);
            Date to = FORMAT.parse(toIso);
            if (from == null || to == null) return 0;
            long diffMs = to.getTime() - from.getTime();
            return (int) (diffMs / (24L * 60L * 60L * 1000L));
        } catch (java.text.ParseException e) {
            return 0;
        }
    }
}
