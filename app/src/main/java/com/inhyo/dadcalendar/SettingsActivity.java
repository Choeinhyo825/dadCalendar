package com.inhyo.dadcalendar;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class SettingsActivity extends AppCompatActivity {

    private ScheduleStore scheduleStore;

    private int selectedYear;
    private int selectedMonth;
    private int selectedDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settings_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        scheduleStore = new ScheduleStore(this);

        int anchorEpoch = scheduleStore.getAnchorEpochDay();
        selectedYear = DateUtils.yearFromEpochDay(anchorEpoch);
        selectedMonth = DateUtils.monthFromEpochDay(anchorEpoch);
        selectedDay = DateUtils.dayFromEpochDay(anchorEpoch);

        MaterialToolbar toolbar = findViewById(R.id.settings_toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView anchorDateText = findViewById(R.id.anchor_date_text);
        RadioGroup anchorShiftGroup = findViewById(R.id.anchor_shift_group);
        MaterialButton pickDateButton = findViewById(R.id.btn_pick_date);
        MaterialButton saveButton = findViewById(R.id.btn_save);

        updateDateLabel(anchorDateText);

        if (scheduleStore.getAnchorShift() == ShiftType.ON_DUTY) {
            anchorShiftGroup.check(R.id.radio_on_duty);
        } else {
            anchorShiftGroup.check(R.id.radio_regular);
        }

        pickDateButton.setOnClickListener(v -> {
            DatePickerDialog dialog = new DatePickerDialog(
                    SettingsActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        selectedYear = year;
                        selectedMonth = month + 1;
                        selectedDay = dayOfMonth;
                        updateDateLabel(anchorDateText);
                    },
                    selectedYear,
                    selectedMonth - 1,
                    selectedDay
            );
            dialog.show();
        });

        saveButton.setOnClickListener(v -> {
            ShiftType shift = anchorShiftGroup.getCheckedRadioButtonId() == R.id.radio_on_duty
                    ? ShiftType.ON_DUTY
                    : ShiftType.REGULAR;
            int epochDay = DateUtils.toEpochDay(selectedYear, selectedMonth, selectedDay);
            scheduleStore.setAnchorKeepingPastOverrides(epochDay, shift);
            WidgetUpdateHelper.updateAllWidgets(this);
            Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_LONG).show();
            finish();
        });
    }

    private void updateDateLabel(TextView anchorDateText) {
        anchorDateText.setText(DateUtils.formatDisplayDate(selectedYear, selectedMonth, selectedDay));
    }
}
