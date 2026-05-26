package com.inhyo.dadcalendar;

public class ScheduleResolver {

    private final ScheduleData store;

    public ScheduleResolver(ScheduleData store) {
        this.store = store;
    }

    public ShiftType resolve(int epochDay) {
        String dateKey = DateUtils.formatDateKey(epochDay);
        ShiftType override = store.getOverride(dateKey);
        if (override != null) {
            return override;
        }
        return computeFromAnchor(epochDay);
    }

    public ShiftType computeFromAnchor(int epochDay) {
        int anchorDay = store.getAnchorEpochDay();
        ShiftType anchorShift = store.getAnchorShift();
        int dayDiff = epochDay - anchorDay;
        int phase = mod(anchorPhase(anchorShift) + dayDiff, ShiftType.CYCLE.length);
        return ShiftType.CYCLE[phase];
    }

    /** 기준일이 CYCLE 안에서 어느 위치인지 (일반=0, 휴무=1, 당직=2) */
    private static int anchorPhase(ShiftType anchorShift) {
        if (anchorShift == ShiftType.ON_DUTY) {
            return 2;
        }
        if (anchorShift == ShiftType.OFF) {
            return 1;
        }
        return 0;
    }

    private static int mod(int value, int divisor) {
        int result = value % divisor;
        return result < 0 ? result + divisor : result;
    }

    public boolean isManual(int epochDay) {
        return store.hasOverride(DateUtils.formatDateKey(epochDay));
    }

    public void setDayShift(int epochDay, ShiftType shiftType) {
        String dateKey = DateUtils.formatDateKey(epochDay);
        if (shiftType == computeFromAnchor(epochDay)) {
            store.clearOverride(dateKey);
        } else {
            store.setOverride(dateKey, shiftType);
        }
    }
}
