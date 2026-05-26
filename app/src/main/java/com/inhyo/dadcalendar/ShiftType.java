package com.inhyo.dadcalendar;

public enum ShiftType {
    REGULAR,
    OFF,
    ON_DUTY,
    ANNUAL_LEAVE;

    /** 자동 계산 주기: 일반 → 휴무 → 당직 → 휴무 */
    public static final ShiftType[] CYCLE = {REGULAR, OFF, ON_DUTY, OFF};

    public static ShiftType fromString(String value) {
        for (ShiftType type : values()) {
            if (type.name().equals(value)) {
                return type;
            }
        }
        return REGULAR;
    }
}
