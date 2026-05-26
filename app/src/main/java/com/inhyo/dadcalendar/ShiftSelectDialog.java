package com.inhyo.dadcalendar;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class ShiftSelectDialog {

    private static final ShiftType[] OPTIONS = {
            ShiftType.REGULAR,
            ShiftType.ON_DUTY,
            ShiftType.ANNUAL_LEAVE,
            ShiftType.OFF
    };

    private ShiftSelectDialog() {
    }

    public interface Listener {
        void onShiftSelected(ShiftType shiftType);
    }

    public static void show(AppCompatActivity activity, int epochDay, Listener listener) {
        View content = LayoutInflater.from(activity).inflate(R.layout.dialog_shift_select, null, false);
        TextView dateTitle = content.findViewById(R.id.dialog_date_title);
        LinearLayout optionsContainer = content.findViewById(R.id.shift_options_container);

        dateTitle.setText(DateUtils.formatPickerTitle(epochDay));

        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setView(content)
                .create();

        for (ShiftType shiftType : OPTIONS) {
            addOption(activity, optionsContainer, shiftType, () -> {
                listener.onShiftSelected(shiftType);
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private static void addOption(
            AppCompatActivity activity,
            LinearLayout container,
            ShiftType shiftType,
            Runnable onSelect
    ) {
        View row = LayoutInflater.from(activity).inflate(R.layout.item_shift_option, container, false);
        TextView label = row.findViewById(R.id.option_label);
        View swatch = row.findViewById(R.id.option_swatch);

        label.setText(DayLabels.shiftName(activity, shiftType));

        int swatchBg = DayAppearanceHelper.swatchBackgroundFor(shiftType);
        if (swatchBg != 0) {
            swatch.setBackgroundResource(swatchBg);
        } else {
            swatch.setBackground(null);
        }

        row.setOnClickListener(v -> onSelect.run());
        container.addView(row);
    }
}
