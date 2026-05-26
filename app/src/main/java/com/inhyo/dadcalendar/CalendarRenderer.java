package com.inhyo.dadcalendar;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;

public final class CalendarRenderer {

    public interface DayClickListener {
        void onDayClick(int epochDay);
    }

    private CalendarRenderer() {
    }

    public static void renderMonth(
            Context context,
            GridLayout grid,
            int year,
            int month,
            int cellHeightPx,
            ScheduleResolver resolver,
            DayClickListener listener
    ) {
        grid.removeAllViews();

        int daysInMonth = DateUtils.daysInMonth(year, month);
        int firstEpochDay = DateUtils.toEpochDay(year, month, 1);
        int startColumn = DateUtils.dayOfWeek(firstEpochDay) - 1;
        int today = DateUtils.todayEpochDay();

        int prevYear = year;
        int prevMonth = month - 1;
        if (prevMonth < 1) {
            prevMonth = 12;
            prevYear = year - 1;
        }
        int nextYear = year;
        int nextMonth = month + 1;
        if (nextMonth > 12) {
            nextMonth = 1;
            nextYear = year + 1;
        }
        int prevMonthDays = DateUtils.daysInMonth(prevYear, prevMonth);

        for (int cell = 0; cell < 42; cell++) {
            View cellView = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, grid, false);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = cellHeightPx;
            params.columnSpec = GridLayout.spec(cell % 7, 1f);
            params.rowSpec = GridLayout.spec(cell / 7);
            params.setMargins(1, 1, 1, 1);
            cellView.setLayoutParams(params);

            View dayMark = cellView.findViewById(R.id.day_mark);
            TextView dayNumber = cellView.findViewById(R.id.day_number);
            View dayNumberCircle = cellView.findViewById(R.id.day_number_circle);
            TextView indicatorManual = cellView.findViewById(R.id.indicator_manual);
            View dayContainer = cellView.findViewById(R.id.day_container);
            dayContainer.setBackgroundResource(android.R.color.transparent);

            int dayIndex = cell - startColumn;
            int displayYear;
            int displayMonth;
            int displayDay;
            boolean isCurrentMonth;

            if (dayIndex < 0) {
                isCurrentMonth = false;
                displayYear = prevYear;
                displayMonth = prevMonth;
                displayDay = prevMonthDays + dayIndex + 1;
            } else if (dayIndex >= daysInMonth) {
                isCurrentMonth = false;
                displayYear = nextYear;
                displayMonth = nextMonth;
                displayDay = dayIndex - daysInMonth + 1;
            } else {
                isCurrentMonth = true;
                displayYear = year;
                displayMonth = month;
                displayDay = dayIndex + 1;
            }

            int epochDay = DateUtils.toEpochDay(displayYear, displayMonth, displayDay);
            ShiftType shift = resolver.resolve(epochDay);
            boolean isToday = epochDay == today;
            boolean isManual = resolver.isManual(epochDay);

            dayNumber.setText(String.valueOf(displayDay));
            DayAppearanceHelper.apply(
                    context,
                    dayMark,
                    dayNumberCircle,
                    dayNumber,
                    indicatorManual,
                    isCurrentMonth,
                    shift,
                    isManual,
                    isToday,
                    epochDay
            );

            dayContainer.setContentDescription(
                    DayLabels.contentDescription(
                            context,
                            displayMonth,
                            displayDay,
                            isCurrentMonth,
                            isToday,
                            shift,
                            isManual
                    )
            );
            if (isCurrentMonth) {
                dayContainer.setClickable(true);
                dayContainer.setOnClickListener(v -> listener.onDayClick(epochDay));
            } else {
                dayContainer.setClickable(false);
                dayContainer.setOnClickListener(null);
            }

            grid.addView(cellView);
        }
    }

    public static void renderWidgetMonth(
            Context context,
            android.widget.RemoteViews remoteViews,
            int year,
            int month,
            ScheduleResolver resolver
    ) {
        remoteViews.setTextViewText(R.id.widget_month_title, DateUtils.formatMonthTitle(year, month));

        int daysInMonth = DateUtils.daysInMonth(year, month);
        int firstEpochDay = DateUtils.toEpochDay(year, month, 1);
        int startColumn = DateUtils.dayOfWeek(firstEpochDay) - 1;
        int today = DateUtils.todayEpochDay();

        int prevYear = year;
        int prevMonth = month - 1;
        if (prevMonth < 1) {
            prevMonth = 12;
            prevYear = year - 1;
        }
        int nextYear = year;
        int nextMonth = month + 1;
        if (nextMonth > 12) {
            nextMonth = 1;
            nextYear = year + 1;
        }
        int prevMonthDays = DateUtils.daysInMonth(prevYear, prevMonth);

        int[] markIds = {
                R.id.w_m00, R.id.w_m01, R.id.w_m02, R.id.w_m03, R.id.w_m04, R.id.w_m05, R.id.w_m06,
                R.id.w_m10, R.id.w_m11, R.id.w_m12, R.id.w_m13, R.id.w_m14, R.id.w_m15, R.id.w_m16,
                R.id.w_m20, R.id.w_m21, R.id.w_m22, R.id.w_m23, R.id.w_m24, R.id.w_m25, R.id.w_m26,
                R.id.w_m30, R.id.w_m31, R.id.w_m32, R.id.w_m33, R.id.w_m34, R.id.w_m35, R.id.w_m36,
                R.id.w_m40, R.id.w_m41, R.id.w_m42, R.id.w_m43, R.id.w_m44, R.id.w_m45, R.id.w_m46,
                R.id.w_m50, R.id.w_m51, R.id.w_m52, R.id.w_m53, R.id.w_m54, R.id.w_m55, R.id.w_m56
        };
        int[] circleIds = {
                R.id.w_c00, R.id.w_c01, R.id.w_c02, R.id.w_c03, R.id.w_c04, R.id.w_c05, R.id.w_c06,
                R.id.w_c10, R.id.w_c11, R.id.w_c12, R.id.w_c13, R.id.w_c14, R.id.w_c15, R.id.w_c16,
                R.id.w_c20, R.id.w_c21, R.id.w_c22, R.id.w_c23, R.id.w_c24, R.id.w_c25, R.id.w_c26,
                R.id.w_c30, R.id.w_c31, R.id.w_c32, R.id.w_c33, R.id.w_c34, R.id.w_c35, R.id.w_c36,
                R.id.w_c40, R.id.w_c41, R.id.w_c42, R.id.w_c43, R.id.w_c44, R.id.w_c45, R.id.w_c46,
                R.id.w_c50, R.id.w_c51, R.id.w_c52, R.id.w_c53, R.id.w_c54, R.id.w_c55, R.id.w_c56
        };
        int[] numberIds = {
                R.id.w_n00, R.id.w_n01, R.id.w_n02, R.id.w_n03, R.id.w_n04, R.id.w_n05, R.id.w_n06,
                R.id.w_n10, R.id.w_n11, R.id.w_n12, R.id.w_n13, R.id.w_n14, R.id.w_n15, R.id.w_n16,
                R.id.w_n20, R.id.w_n21, R.id.w_n22, R.id.w_n23, R.id.w_n24, R.id.w_n25, R.id.w_n26,
                R.id.w_n30, R.id.w_n31, R.id.w_n32, R.id.w_n33, R.id.w_n34, R.id.w_n35, R.id.w_n36,
                R.id.w_n40, R.id.w_n41, R.id.w_n42, R.id.w_n43, R.id.w_n44, R.id.w_n45, R.id.w_n46,
                R.id.w_n50, R.id.w_n51, R.id.w_n52, R.id.w_n53, R.id.w_n54, R.id.w_n55, R.id.w_n56
        };

        for (int cell = 0; cell < markIds.length; cell++) {
            int markId = markIds[cell];
            int circleId = circleIds[cell];
            int numberId = numberIds[cell];
            int dayIndex = cell - startColumn;

            int displayYear;
            int displayMonth;
            int displayDay;
            boolean isCurrentMonth;

            if (dayIndex < 0) {
                isCurrentMonth = false;
                displayYear = prevYear;
                displayMonth = prevMonth;
                displayDay = prevMonthDays + dayIndex + 1;
            } else if (dayIndex >= daysInMonth) {
                isCurrentMonth = false;
                displayYear = nextYear;
                displayMonth = nextMonth;
                displayDay = dayIndex - daysInMonth + 1;
            } else {
                isCurrentMonth = true;
                displayYear = year;
                displayMonth = month;
                displayDay = dayIndex + 1;
            }

            int epochDay = DateUtils.toEpochDay(displayYear, displayMonth, displayDay);
            ShiftType shift = resolver.resolve(epochDay);
            boolean isToday = epochDay == today;

            remoteViews.setTextViewText(numberId, String.valueOf(displayDay));

            int markBg = DayAppearanceHelper.widgetMarkBackgroundFor(isCurrentMonth, shift);
            remoteViews.setInt(markId, "setBackgroundResource", markBg);

            int circleBg = DayAppearanceHelper.widgetTodayCircleBackgroundFor(isCurrentMonth, isToday);
            remoteViews.setInt(circleId, "setBackgroundResource", circleBg);
            remoteViews.setInt(
                    numberId,
                    "setTextColor",
                    DayAppearanceHelper.widgetDayNumberColorFor(
                            context,
                            isCurrentMonth,
                            isToday,
                            shift,
                            epochDay
                    )
            );
            remoteViews.setInt(numberId, "setPaintFlags", android.graphics.Paint.ANTI_ALIAS_FLAG);
        }
    }
}
