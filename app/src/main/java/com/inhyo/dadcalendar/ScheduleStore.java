package com.inhyo.dadcalendar;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;

public class ScheduleStore implements ScheduleData {

    private static final String PREFS_NAME = "dad_schedule";
    private static final String KEY_ANCHOR_EPOCH_DAY = "anchor_epoch_day";
    private static final String KEY_ANCHOR_SHIFT = "anchor_shift";
    private static final String KEY_OVERRIDES = "overrides";
    private static final String OVERRIDE_SEPARATOR = ";";
    private static final String OVERRIDE_PAIR_SEPARATOR = "=";

    private final SharedPreferences preferences;

    public ScheduleStore(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public int getAnchorEpochDay() {
        int stored = preferences.getInt(KEY_ANCHOR_EPOCH_DAY, Integer.MIN_VALUE);
        if (stored == Integer.MIN_VALUE) {
            return DateUtils.todayEpochDay();
        }
        return stored;
    }

    public ShiftType getAnchorShift() {
        return ShiftType.fromString(
                preferences.getString(KEY_ANCHOR_SHIFT, ShiftType.REGULAR.name())
        );
    }

    public void setAnchor(int epochDay, ShiftType shiftType) {
        preferences.edit()
                .putInt(KEY_ANCHOR_EPOCH_DAY, epochDay)
                .putString(KEY_ANCHOR_SHIFT, shiftType.name())
                .apply();
    }

    /**
     * 기준일을 저장하고, 오늘 이전 수동 변경만 유지합니다. 오늘·미래 수동 변경은 초기화됩니다.
     */
    public void setAnchorKeepingPastOverrides(int anchorEpochDay, ShiftType shiftType) {
        Map<String, ShiftType> kept = filterOverridesBeforeToday(getOverrides(), DateUtils.todayEpochDay());
        preferences.edit()
                .putInt(KEY_ANCHOR_EPOCH_DAY, anchorEpochDay)
                .putString(KEY_ANCHOR_SHIFT, shiftType.name())
                .apply();
        saveOverrides(kept);
    }

    static Map<String, ShiftType> filterOverridesBeforeToday(
            Map<String, ShiftType> overrides,
            int todayEpochDay
    ) {
        Map<String, ShiftType> kept = new HashMap<>();
        for (Map.Entry<String, ShiftType> entry : overrides.entrySet()) {
            if (DateUtils.parseDateKey(entry.getKey()) < todayEpochDay) {
                kept.put(entry.getKey(), entry.getValue());
            }
        }
        return kept;
    }

    public Map<String, ShiftType> getOverrides() {
        Map<String, ShiftType> overrides = new HashMap<>();
        String raw = preferences.getString(KEY_OVERRIDES, "");
        if (raw == null || raw.isEmpty()) {
            return overrides;
        }
        for (String pair : raw.split(OVERRIDE_SEPARATOR)) {
            if (pair.isEmpty()) {
                continue;
            }
            String[] parts = pair.split(OVERRIDE_PAIR_SEPARATOR, 2);
            if (parts.length == 2) {
                overrides.put(parts[0], ShiftType.fromString(parts[1]));
            }
        }
        return overrides;
    }

    public ShiftType getOverride(String dateKey) {
        return getOverrides().get(dateKey);
    }

    public boolean hasOverride(String dateKey) {
        return getOverrides().containsKey(dateKey);
    }

    public void setOverride(String dateKey, ShiftType shiftType) {
        Map<String, ShiftType> overrides = getOverrides();
        overrides.put(dateKey, shiftType);
        saveOverrides(overrides);
    }

    @Override
    public void clearOverride(String dateKey) {
        Map<String, ShiftType> overrides = getOverrides();
        overrides.remove(dateKey);
        saveOverrides(overrides);
    }

    private void saveOverrides(Map<String, ShiftType> overrides) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, ShiftType> entry : overrides.entrySet()) {
            if (builder.length() > 0) {
                builder.append(OVERRIDE_SEPARATOR);
            }
            builder.append(entry.getKey())
                    .append(OVERRIDE_PAIR_SEPARATOR)
                    .append(entry.getValue().name());
        }
        preferences.edit().putString(KEY_OVERRIDES, builder.toString()).apply();
    }
}
