package com.inhyo.dadcalendar;

import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.NumberPicker;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class MonthYearPickerDialog {

    private static final int YEAR_MIN = 2000;
    private static final int YEAR_MAX = 2099;

    private MonthYearPickerDialog() {
    }

    public interface Listener {
        void onMonthYearSelected(int year, int month);
    }

    public static void show(
            AppCompatActivity activity,
            int year,
            int month,
            Listener listener
    ) {
        View content = LayoutInflater.from(activity).inflate(R.layout.dialog_month_year_picker, null, false);
        NumberPicker yearPicker = content.findViewById(R.id.year_picker);
        NumberPicker monthPicker = content.findViewById(R.id.month_picker);

        yearPicker.setMinValue(YEAR_MIN);
        yearPicker.setMaxValue(YEAR_MAX);
        yearPicker.setValue(clampYear(year));
        yearPicker.setWrapSelectorWheel(false);

        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setValue(clampMonth(month));
        monthPicker.setWrapSelectorWheel(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            monthPicker.setFormatter(value -> value + "월");
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.pick_month_year)
                .setView(content)
                .setPositiveButton(android.R.string.ok, (d, which) -> listener.onMonthYearSelected(
                        yearPicker.getValue(),
                        monthPicker.getValue()
                ))
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        dialog.show();
    }

    private static int clampYear(int year) {
        return Math.max(YEAR_MIN, Math.min(YEAR_MAX, year));
    }

    private static int clampMonth(int month) {
        return Math.max(1, Math.min(12, month));
    }
}
