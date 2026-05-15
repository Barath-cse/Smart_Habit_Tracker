package com.habittracker.app.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Utility class for date and time operations used across the app.
 */
public class DateUtils {

    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DISPLAY_FORMAT = "MMM dd, yyyy";
    public static final String TIME_FORMAT = "HH:mm";
    public static final String TIME_DISPLAY_FORMAT = "hh:mm a";

    private static final SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());

    /** Returns today's date as "yyyy-MM-dd" string */
    public static String getTodayDate() {
        return sdf.format(new Date());
    }

    /** Returns yesterday's date as "yyyy-MM-dd" string */
    public static String getYesterdayDate() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        return sdf.format(cal.getTime());
    }

    /** Returns a date N days ago as "yyyy-MM-dd" */
    public static String getDateNDaysAgo(int n) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -n);
        return sdf.format(cal.getTime());
    }

    /** Returns the current hour (0-23) */
    public static int getCurrentHour() {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
    }

    /**
     * Formats a "HH:mm" time string to "hh:mm AM/PM" display format.
     */
    public static String formatTimeForDisplay(String timeString) {
        try {
            SimpleDateFormat input  = new SimpleDateFormat(TIME_FORMAT, Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat(TIME_DISPLAY_FORMAT, Locale.getDefault());
            return output.format(input.parse(timeString));
        } catch (Exception e) {
            return timeString;
        }
    }

    /**
     * Formats a timestamp (ms) to "MMM dd, yyyy" display string.
     */
    public static String formatTimestamp(long timestamp) {
        SimpleDateFormat displaySdf = new SimpleDateFormat(DISPLAY_FORMAT, Locale.getDefault());
        return displaySdf.format(new Date(timestamp));
    }

    /**
     * Returns true if dateA comes immediately before dateB (consecutive days).
     */
    public static boolean isConsecutive(String dateA, String dateB) {
        try {
            Date a = sdf.parse(dateA);
            Date b = sdf.parse(dateB);
            if (a == null || b == null) return false;
            long diffMillis = b.getTime() - a.getTime();
            long oneDayMillis = 24L * 60 * 60 * 1000;
            return diffMillis == oneDayMillis;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns day-of-week label (Mon, Tue, ...) for the date N days ago.
     */
    public static String getDayLabel(int daysAgo) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -daysAgo);
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        return dayFormat.format(cal.getTime());
    }

    /**
     * Returns a list of the past 7 day date strings (oldest first).
     */
    public static String[] getLast7DayDates() {
        String[] dates = new String[7];
        for (int i = 6; i >= 0; i--) {
            dates[6 - i] = getDateNDaysAgo(i);
        }
        return dates;
    }

    /**
     * Returns the short month name for the given month index (1-12).
     */
    public static String getMonthLabel(int monthIndex) {
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun",
                           "Jul","Aug","Sep","Oct","Nov","Dec"};
        if (monthIndex >= 1 && monthIndex <= 12) {
            return months[monthIndex - 1];
        }
        return "";
    }
}
