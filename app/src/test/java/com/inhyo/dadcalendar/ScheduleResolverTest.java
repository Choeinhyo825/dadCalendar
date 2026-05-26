package com.inhyo.dadcalendar;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ScheduleResolverTest {

    private InMemoryScheduleData store;
    private ScheduleResolver resolver;

    @Before
    public void setUp() {
        store = new InMemoryScheduleData();
        resolver = new ScheduleResolver(store);
    }

    @Test
    public void followsFourDayCycleFromMay2026() {
        int anchor = DateUtils.toEpochDay(2026, 5, 1);
        store.anchorEpochDay = anchor;
        store.anchorShift = ShiftType.REGULAR;

        assertEquals(ShiftType.REGULAR, resolver.resolve(anchor));
        assertEquals(ShiftType.OFF, resolver.resolve(anchor + 1));
        assertEquals(ShiftType.ON_DUTY, resolver.resolve(anchor + 2));
        assertEquals(ShiftType.OFF, resolver.resolve(anchor + 3));
        assertEquals(ShiftType.REGULAR, resolver.resolve(anchor + 4));
        assertEquals(ShiftType.OFF, resolver.resolve(anchor + 5));
        assertEquals(ShiftType.ON_DUTY, resolver.resolve(anchor + 6));
        assertEquals(ShiftType.OFF, resolver.resolve(anchor + 7));
    }

    @Test
    public void anchorOnDutyAlignsToCycle() {
        int anchor = DateUtils.toEpochDay(2026, 5, 3);
        store.anchorEpochDay = anchor;
        store.anchorShift = ShiftType.ON_DUTY;

        assertEquals(ShiftType.ON_DUTY, resolver.resolve(anchor));
        assertEquals(ShiftType.OFF, resolver.resolve(anchor + 1));
        assertEquals(ShiftType.REGULAR, resolver.resolve(anchor + 2));
        assertEquals(ShiftType.OFF, resolver.resolve(anchor - 1));
    }

    @Test
    public void manualOverrideTakesPrecedence() {
        int anchor = DateUtils.toEpochDay(2026, 5, 10);
        store.anchorEpochDay = anchor;
        store.anchorShift = ShiftType.REGULAR;
        int day = anchor + 2;
        String key = DateUtils.formatDateKey(day);

        store.overrides.put(key, ShiftType.ON_DUTY);
        assertTrue(resolver.isManual(day));
        assertEquals(ShiftType.ON_DUTY, resolver.resolve(day));
    }

    @Test
    public void setDayShiftStoresManualOverride() {
        int anchor = DateUtils.toEpochDay(2026, 5, 10);
        store.anchorEpochDay = anchor;
        store.anchorShift = ShiftType.REGULAR;
        int day = anchor + 1;

        assertEquals(ShiftType.OFF, resolver.resolve(day));
        resolver.setDayShift(day, ShiftType.ANNUAL_LEAVE);
        assertEquals(ShiftType.ANNUAL_LEAVE, resolver.resolve(day));
        assertTrue(resolver.isManual(day));
    }

    @Test
    public void setDayShiftClearsOverrideWhenMatchesComputed() {
        int anchor = DateUtils.toEpochDay(2026, 5, 10);
        store.anchorEpochDay = anchor;
        store.anchorShift = ShiftType.REGULAR;
        int day = anchor + 1;

        resolver.setDayShift(day, ShiftType.ANNUAL_LEAVE);
        assertTrue(resolver.isManual(day));

        resolver.setDayShift(day, ShiftType.OFF);
        assertEquals(ShiftType.OFF, resolver.resolve(day));
        assertFalse(resolver.isManual(day));
    }

    private static class InMemoryScheduleData implements ScheduleData {
        int anchorEpochDay = DateUtils.toEpochDay(2026, 5, 1);
        ShiftType anchorShift = ShiftType.REGULAR;
        final Map<String, ShiftType> overrides = new HashMap<>();

        @Override
        public int getAnchorEpochDay() {
            return anchorEpochDay;
        }

        @Override
        public ShiftType getAnchorShift() {
            return anchorShift;
        }

        @Override
        public ShiftType getOverride(String dateKey) {
            return overrides.get(dateKey);
        }

        @Override
        public boolean hasOverride(String dateKey) {
            return overrides.containsKey(dateKey);
        }

        @Override
        public void setOverride(String dateKey, ShiftType shiftType) {
            overrides.put(dateKey, shiftType);
        }

        @Override
        public void clearOverride(String dateKey) {
            overrides.remove(dateKey);
        }
    }
}
