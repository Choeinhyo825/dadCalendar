package com.inhyo.dadcalendar;

import android.content.Context;

public final class DayLabels {

    private DayLabels() {
    }

    public static String shiftName(Context context, ShiftType shift) {
        if (shift == ShiftType.ON_DUTY) {
            return context.getString(R.string.shift_on_duty);
        }
        if (shift == ShiftType.REGULAR) {
            return context.getString(R.string.shift_regular);
        }
        if (shift == ShiftType.ANNUAL_LEAVE) {
            return context.getString(R.string.shift_annual);
        }
        return context.getString(R.string.shift_off);
    }

    public static String contentDescription(
            Context context,
            int month,
            int day,
            boolean isCurrentMonth,
            boolean isToday,
            ShiftType shift,
            boolean isManual
    ) {
        StringBuilder builder = new StringBuilder();
        if (isToday) {
            builder.append(context.getString(R.string.today_label)).append(", ");
        }
        builder.append(context.getString(R.string.day_desc_format, month, day));
        if (!isCurrentMonth) {
            builder.append(", ").append(context.getString(R.string.other_month));
        }
        builder.append(", ").append(shiftName(context, shift));
        if (isManual) {
            builder.append(", ").append(context.getString(R.string.manual_changed));
        }
        return builder.toString();
    }
}
