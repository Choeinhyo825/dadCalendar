package com.inhyo.dadcalendar;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ScheduleStoreOverrideFilterTest {

    @Test
    public void keepsOnlyOverridesBeforeToday() {
        int today = DateUtils.toEpochDay(2026, 5, 21);
        int yesterday = today - 1;
        int tomorrow = today + 1;

        Map<String, ShiftType> overrides = new HashMap<>();
        overrides.put(DateUtils.formatDateKey(yesterday), ShiftType.ANNUAL_LEAVE);
        overrides.put(DateUtils.formatDateKey(today), ShiftType.ON_DUTY);
        overrides.put(DateUtils.formatDateKey(tomorrow), ShiftType.REGULAR);

        Map<String, ShiftType> kept = ScheduleStore.filterOverridesBeforeToday(overrides, today);

        assertEquals(1, kept.size());
        assertTrue(kept.containsKey(DateUtils.formatDateKey(yesterday)));
        assertFalse(kept.containsKey(DateUtils.formatDateKey(today)));
        assertFalse(kept.containsKey(DateUtils.formatDateKey(tomorrow)));
    }
}
