package com.inhyo.dadcalendar;

import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    private ScheduleStore scheduleStore;
    private ScheduleResolver scheduleResolver;

    private int viewYear;
    private int viewMonth;

    private static final long MONTH_SLIDE_DURATION_MS = 220L;

    private TextView monthTitle;
    private MaterialCardView calendarCard;
    private LinearLayout legendContainer;
    private CalendarSwipeLayout calendarSwipeTarget;
    private GridLayout calendarGrid;
    private GridLayout calendarGridAlt;
    private boolean monthChangeAnimating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        scheduleStore = new ScheduleStore(this);
        scheduleResolver = new ScheduleResolver(scheduleStore);

        monthTitle = findViewById(R.id.month_title);
        calendarCard = findViewById(R.id.calendar_card);
        legendContainer = findViewById(R.id.legend_container);
        calendarSwipeTarget = findViewById(R.id.calendar_swipe_target);
        calendarGrid = findViewById(R.id.calendar_grid);
        calendarGridAlt = findViewById(R.id.calendar_grid_alt);
        MaterialButton goTodayButton = findViewById(R.id.btn_go_today);
        ImageButton prevMonth = findViewById(R.id.btn_prev_month);
        ImageButton nextMonth = findViewById(R.id.btn_next_month);

        int today = DateUtils.todayEpochDay();
        viewYear = DateUtils.yearFromEpochDay(today);
        viewMonth = DateUtils.monthFromEpochDay(today);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_share) {
                shareCurrentMonth();
                return true;
            }
            if (itemId == R.id.action_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });

        goTodayButton.setOnClickListener(v -> goToToday());
        monthTitle.setOnClickListener(v -> showMonthYearPicker());
        prevMonth.setOnClickListener(v -> changeMonth(-1));
        nextMonth.setOnClickListener(v -> changeMonth(1));
        calendarSwipeTarget.setSwipeCallback(new CalendarSwipeLayout.Callback() {
            @Override
            public void onSwipePreviousMonth() {
                changeMonth(-1);
            }

            @Override
            public void onSwipeNextMonth() {
                changeMonth(1);
            }
        });

        renderCalendar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderCalendar();
    }

    private void goToToday() {
        int today = DateUtils.todayEpochDay();
        viewYear = DateUtils.yearFromEpochDay(today);
        viewMonth = DateUtils.monthFromEpochDay(today);
        renderCalendar();
    }

    private void showMonthYearPicker() {
        if (monthChangeAnimating) {
            return;
        }
        MonthYearPickerDialog.show(this, viewYear, viewMonth, (year, month) -> {
            if (year == viewYear && month == viewMonth) {
                return;
            }
            viewYear = year;
            viewMonth = month;
            renderCalendar();
        });
    }

    private void shareCurrentMonth() {
        if (monthChangeAnimating) {
            Toast.makeText(this, R.string.share_while_animating, Toast.LENGTH_SHORT).show();
            return;
        }
        CalendarShareHelper.shareMonthCalendar(
                this,
                calendarCard,
                legendContainer,
                viewYear,
                viewMonth
        );
    }

    private void changeMonth(int delta) {
        if (monthChangeAnimating) {
            return;
        }
        int width = calendarGrid.getWidth();
        if (width <= 0 || calendarGrid.getChildCount() == 0) {
            applyMonthChange(delta);
            renderCalendar();
            return;
        }
        animateMonthChange(delta);
    }

    private void applyMonthChange(int delta) {
        viewMonth += delta;
        if (viewMonth < 1) {
            viewMonth = 12;
            viewYear--;
        } else if (viewMonth > 12) {
            viewMonth = 1;
            viewYear++;
        }
    }

    private void animateMonthChange(int delta) {
        int width = calendarGrid.getWidth();
        float exitX = delta > 0 ? -width : width;
        float enterFromX = delta > 0 ? width : -width;

        applyMonthChange(delta);
        monthTitle.setText(DateUtils.formatMonthTitle(viewYear, viewMonth));

        int cellHeight = calendarGrid.getHeight() > 0
                ? calendarGrid.getHeight() / 6
                : dpToPx(52);
        populateCalendarGrid(calendarGridAlt, viewYear, viewMonth, cellHeight);

        calendarGrid.animate().cancel();
        calendarGridAlt.animate().cancel();

        calendarGridAlt.setVisibility(View.VISIBLE);
        calendarGridAlt.setAlpha(1f);
        calendarGridAlt.setTranslationX(enterFromX);

        monthChangeAnimating = true;
        calendarGrid.animate()
                .translationX(exitX)
                .setDuration(MONTH_SLIDE_DURATION_MS)
                .start();
        calendarGridAlt.animate()
                .translationX(0f)
                .setDuration(MONTH_SLIDE_DURATION_MS)
                .withEndAction(this::finishMonthChangeAnimation)
                .start();
    }

    private void finishMonthChangeAnimation() {
        monthChangeAnimating = false;

        calendarGrid.setVisibility(View.GONE);
        calendarGrid.setTranslationX(0f);
        calendarGrid.setAlpha(1f);
        calendarGrid.removeAllViews();

        calendarGridAlt.setTranslationX(0f);
        calendarGridAlt.setAlpha(1f);

        GridLayout previous = calendarGrid;
        calendarGrid = calendarGridAlt;
        calendarGridAlt = previous;
    }

    private void renderCalendar() {
        monthChangeAnimating = false;
        monthTitle.setText(DateUtils.formatMonthTitle(viewYear, viewMonth));
        calendarGrid.animate().cancel();
        calendarGridAlt.animate().cancel();
        calendarGrid.setVisibility(View.VISIBLE);
        calendarGrid.setTranslationX(0f);
        calendarGrid.setAlpha(1f);
        calendarGridAlt.setVisibility(View.GONE);
        calendarGridAlt.setTranslationX(0f);
        calendarGridAlt.setAlpha(1f);
        calendarGridAlt.removeAllViews();
        calendarGrid.post(() -> populateCalendarGrid(
                calendarGrid,
                viewYear,
                viewMonth,
                cellHeightFor(calendarGrid)
        ));
    }

    private void populateCalendarGrid(
            GridLayout grid,
            int year,
            int month,
            int cellHeightPx
    ) {
        CalendarRenderer.renderMonth(
                this,
                grid,
                year,
                month,
                cellHeightPx,
                scheduleResolver,
                this::showShiftPicker
        );
    }

    private int cellHeightFor(GridLayout grid) {
        int gridHeight = grid.getHeight();
        return gridHeight > 0 ? gridHeight / 6 : dpToPx(52);
    }

    private void showShiftPicker(int epochDay) {
        if (DateUtils.yearFromEpochDay(epochDay) != viewYear
                || DateUtils.monthFromEpochDay(epochDay) != viewMonth) {
            return;
        }
        ShiftSelectDialog.show(this, epochDay, shiftType -> {
            scheduleResolver.setDayShift(epochDay, shiftType);
            renderCalendar();
            WidgetUpdateHelper.updateAllWidgets(this);
        });
    }

    private int dpToPx(int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()
        ));
    }
}
