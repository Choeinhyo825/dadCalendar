package com.inhyo.dadcalendar;

public interface ScheduleData {

    int getAnchorEpochDay();

    ShiftType getAnchorShift();

    ShiftType getOverride(String dateKey);

    boolean hasOverride(String dateKey);

    void setOverride(String dateKey, ShiftType shiftType);

    void clearOverride(String dateKey);
}
