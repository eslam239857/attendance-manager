package com.eslamhesuien.attendance;

/**
 * One saved attendance record.
 * There is one record for every student on every date that attendance was taken.
 */
public class AttendanceRecord {

    private final String date;
    private final String studentName;
    private final String studentNumber;
    private final boolean present;

    public AttendanceRecord(String date, String studentName, String studentNumber, boolean present) {
        this.date = date;
        this.studentName = studentName;
        this.studentNumber = studentNumber;
        this.present = present;
    }

    public String getDate() {
        return date;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public boolean isPresent() {
        return present;
    }
}
