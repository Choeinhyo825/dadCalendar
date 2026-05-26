package com.inhyo.dadcalendar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public final class DateUtils {

    private DateUtils() {
    }

    public static Calendar calendarFor(int year, int month, int day) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month - 1);
        calendar.set(Calendar.DAY_OF_MONTH, day);
        calendar.set(Calendar.HOUR_OF_DAY, 12);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
    }

    public static int toEpochDay(int year, int month, int day) {
        Calendar target = calendarFor(year, month, day);
        Calendar epoch = calendarFor(1970, 1, 1);
        long diffMillis = target.getTimeInMillis() - epoch.getTimeInMillis();
        return (int) (diffMillis / (24L * 60L * 60L * 1000L));
    }

    public static int yearFromEpochDay(int epochDay) {
        return fieldsFromEpochDay(epochDay)[0];
    }

    public static int monthFromEpochDay(int epochDay) {
        return fieldsFromEpochDay(epochDay)[1];
    }

    public static int dayFromEpochDay(int epochDay) {
        return fieldsFromEpochDay(epochDay)[2];
    }

    private static int[] fieldsFromEpochDay(int epochDay) {
        Calendar calendar = calendarFor(1970, 1, 1);
        calendar.add(Calendar.DAY_OF_MONTH, epochDay);
        return new int[]{
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH)
        };
    }

    public static int daysInMonth(int year, int month) {
        Calendar calendar = calendarFor(year, month, 1);
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    /** Calendar.DAY_OF_WEEK: 일=1 … 토=7 */
    public static int dayOfWeek(int epochDay) {
        Calendar calendar = calendarFor(1970, 1, 1);
        calendar.add(Calendar.DAY_OF_MONTH, epochDay);
        return calendar.get(Calendar.DAY_OF_WEEK);
    }

    public static boolean isSunday(int epochDay) {
        return dayOfWeek(epochDay) == Calendar.SUNDAY;
    }

    public static boolean isSaturday(int epochDay) {
        return dayOfWeek(epochDay) == Calendar.SATURDAY;
    }

    public static String formatDateKey(int epochDay) {
        int year = yearFromEpochDay(epochDay);
        int month = monthFromEpochDay(epochDay);
        int day = dayFromEpochDay(epochDay);
        return String.format(Locale.KOREAN, "%04d-%02d-%02d", year, month, day);
    }

    public static int parseDateKey(String key) {
        String[] parts = key.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int day = Integer.parseInt(parts[2]);
        return toEpochDay(year, month, day);
    }

    public static String formatMonthTitle(int year, int month) {
        return String.format(Locale.KOREAN, "%d년 %d월", year, month);
    }

    public static String formatDisplayDate(int year, int month, int day) {
        return formatPickerTitle(toEpochDay(year, month, day));
    }

    public static String formatPickerTitle(int epochDay) {
        Calendar calendar = calendarFor(
                yearFromEpochDay(epochDay),
                monthFromEpochDay(epochDay),
                dayFromEpochDay(epochDay)
        );
        SimpleDateFormat format = new SimpleDateFormat("yyyy년 M월 d일 EEEE", Locale.KOREAN);
        return format.format(calendar.getTime());
    }

    public static int todayEpochDay() {
        Calendar today = Calendar.getInstance();
        return toEpochDay(
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH) + 1,
                today.get(Calendar.DAY_OF_MONTH)
        );
    }
}
