package com.inhyo.dadcalendar;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

public final class DayAppearanceHelper {

    private DayAppearanceHelper() {
    }

    public static void apply(
            Context context,
            View dayMark,
            View dayNumberCircle,
            TextView dayNumber,
            TextView indicatorManual,
            boolean isCurrentMonth,
            ShiftType shift,
            boolean isManual,
            boolean isToday,
            int epochDay
    ) {
        dayNumber.setPaintFlags(dayNumber.getPaintFlags() & ~android.graphics.Paint.UNDERLINE_TEXT_FLAG);
        applyManualIndicator(context, indicatorManual, isCurrentMonth, isManual);
        applyTodayNumberCircle(context, dayNumberCircle, isCurrentMonth, isToday);

        if (!isCurrentMonth) {
            clearMark(dayMark);
            dayNumber.setTextColor(ContextCompat.getColor(context, R.color.adjacent_month_text));
            dayNumber.setTypeface(dayNumber.getTypeface(), Typeface.NORMAL);
            return;
        }

        if (shift == ShiftType.ON_DUTY) {
            applyMark(dayMark, dayNumber, R.drawable.bg_mark_filled, context);
        } else if (shift == ShiftType.REGULAR) {
            applyMark(dayMark, dayNumber, R.drawable.bg_mark_outlined, context);
        } else if (shift == ShiftType.ANNUAL_LEAVE) {
            applyMark(dayMark, dayNumber, R.drawable.bg_mark_annual, context);
        } else {
            clearMark(dayMark);
            dayNumber.setTypeface(dayNumber.getTypeface(), Typeface.NORMAL);
        }

        if (isToday) {
            dayNumber.setTextColor(ContextCompat.getColor(context, R.color.day_text_on_dark));
        } else {
            dayNumber.setTextColor(dayNumberColorFor(context, isCurrentMonth, shift, epochDay));
        }
    }

    private static void applyManualIndicator(
            Context context,
            TextView indicatorManual,
            boolean isCurrentMonth,
            boolean isManual
    ) {
        if (indicatorManual == null) {
            return;
        }
        if (isCurrentMonth && isManual) {
            indicatorManual.setText(context.getString(R.string.manual_mark));
            indicatorManual.setVisibility(View.VISIBLE);
            indicatorManual.setTextColor(ContextCompat.getColor(context, R.color.mark_stroke));
        } else {
            indicatorManual.setText("");
            indicatorManual.setVisibility(View.GONE);
        }
    }

    private static void applyTodayNumberCircle(
            Context context,
            View dayNumberCircle,
            boolean isCurrentMonth,
            boolean isToday
    ) {
        if (dayNumberCircle == null) {
            return;
        }
        if (isCurrentMonth && isToday) {
            dayNumberCircle.setBackgroundResource(R.drawable.bg_mark_today);
            dayNumberCircle.setContentDescription(context.getString(R.string.today_label));
        } else {
            dayNumberCircle.setBackground(null);
            dayNumberCircle.setContentDescription(null);
        }
    }

    private static void applyMark(
            View dayMark,
            TextView dayNumber,
            int markDrawable,
            Context context
    ) {
        dayMark.setBackgroundResource(markDrawable);
        dayNumber.setTypeface(dayNumber.getTypeface(), Typeface.BOLD);
    }

    private static void clearMark(View dayMark) {
        dayMark.setBackground(null);
    }

    public static int widgetMarkBackgroundFor(boolean isCurrentMonth, ShiftType shift) {
        if (!isCurrentMonth) {
            return 0;
        }
        return markBackgroundFor(shift);
    }

    public static int widgetTodayCircleBackgroundFor(boolean isCurrentMonth, boolean isToday) {
        if (isCurrentMonth && isToday) {
            return R.drawable.bg_mark_today;
        }
        return 0;
    }

    public static int widgetDayNumberColorFor(
            Context context,
            boolean isCurrentMonth,
            boolean isToday,
            ShiftType shift,
            int epochDay
    ) {
        if (isCurrentMonth && isToday) {
            return ContextCompat.getColor(context, R.color.day_text_on_dark);
        }
        return dayNumberColorFor(context, isCurrentMonth, shift, epochDay);
    }

    public static int markBackgroundFor(ShiftType shift) {
        if (shift == ShiftType.ON_DUTY) {
            return R.drawable.bg_mark_filled;
        }
        if (shift == ShiftType.ANNUAL_LEAVE) {
            return R.drawable.bg_mark_annual;
        }
        if (shift == ShiftType.REGULAR) {
            return R.drawable.bg_mark_outlined;
        }
        return 0;
    }

    public static int swatchBackgroundFor(ShiftType shift) {
        return markBackgroundFor(shift);
    }

    public static int dayNumberColorFor(
            Context context,
            boolean isCurrentMonth,
            ShiftType shift,
            int epochDay
    ) {
        if (!isCurrentMonth) {
            return ContextCompat.getColor(context, R.color.adjacent_month_text);
        }
        if (shift == ShiftType.ON_DUTY) {
            return dutyNumberColorFor(context, epochDay);
        }
        if (DateUtils.isSunday(epochDay)) {
            return ContextCompat.getColor(context, R.color.sunday_text);
        }
        if (DateUtils.isSaturday(epochDay)) {
            return ContextCompat.getColor(context, R.color.saturday_text);
        }
        return ContextCompat.getColor(context, R.color.day_text);
    }

    private static int dutyNumberColorFor(Context context, int epochDay) {
        boolean dutyLightBackground = isDarkTheme(context);
        if (DateUtils.isSunday(epochDay)) {
            return ContextCompat.getColor(
                    context,
                    dutyLightBackground ? R.color.sunday_text : R.color.sunday_text_on_dark
            );
        }
        if (DateUtils.isSaturday(epochDay)) {
            return ContextCompat.getColor(
                    context,
                    dutyLightBackground ? R.color.saturday_text : R.color.saturday_text_on_dark
            );
        }
        return ContextCompat.getColor(context, R.color.mark_duty_text);
    }

    private static boolean isDarkTheme(Context context) {
        int nightMode = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES;
    }
}
