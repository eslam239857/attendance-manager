package com.eslamhesuien.attendance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simple in-memory storage for the whole app.
 *
 * The data lives in two static lists. They are created when the app starts and
 * they are lost when the app process is closed, which is on purpose for this
 * project: no database and no backend are used.
 */
public class AttendanceStore {

    private static final List<Student> students = new ArrayList<>();
    private static final List<AttendanceRecord> records = new ArrayList<>();
    private static boolean studentsLoaded = false;

    // This class is only used through its static methods.
    private AttendanceStore() {
    }

    /** Returns the class list, and fills it with sample students the first time. */
    public static List<Student> getStudents() {
        loadSampleStudents();
        return students;
    }

    /** Every attendance record that has been saved in this session. */
    public static List<AttendanceRecord> getRecords() {
        return records;
    }

    /** Saves a group of records, usually all students for one date. */
    public static void addRecords(List<AttendanceRecord> newRecords) {
        records.addAll(newRecords);
    }

    /** Deletes everything that was saved. */
    public static void clearRecords() {
        records.clear();
    }

    /** All records saved for one date, for example "19/12/2026". */
    public static List<AttendanceRecord> getRecordsForDate(String date) {
        List<AttendanceRecord> result = new ArrayList<>();
        for (AttendanceRecord record : records) {
            if (record.getDate().equals(date)) {
                result.add(record);
            }
        }
        return result;
    }

    /** Number of students marked present on one date. */
    public static int countPresentOn(String date) {
        int count = 0;
        for (AttendanceRecord record : records) {
            if (record.getDate().equals(date) && record.isPresent()) {
                count++;
            }
        }
        return count;
    }

    /** Number of saved records on one date, present and absent together. */
    public static int countRecordsOn(String date) {
        return getRecordsForDate(date).size();
    }

    /** How many times this student was marked present. */
    public static int countPresentForStudent(String studentNumber) {
        int count = 0;
        for (AttendanceRecord record : records) {
            if (record.getStudentNumber().equals(studentNumber) && record.isPresent()) {
                count++;
            }
        }
        return count;
    }

    /** How many records exist for this student. */
    public static int countRecordsForStudent(String studentNumber) {
        int count = 0;
        for (AttendanceRecord record : records) {
            if (record.getStudentNumber().equals(studentNumber)) {
                count++;
            }
        }
        return count;
    }

    /**
     * The dates that have saved records, newest first.
     * The newest date is the one that was saved last.
     */
    public static List<String> getDates() {
        List<String> dates = new ArrayList<>();
        for (AttendanceRecord record : records) {
            if (!dates.contains(record.getDate())) {
                dates.add(record.getDate());
            }
        }
        Collections.reverse(dates);
        return dates;
    }

    /** The date that was saved last, or an empty text when nothing is saved. */
    public static String getLastDate() {
        List<String> dates = getDates();
        if (dates.isEmpty()) {
            return "";
        }
        return dates.get(0);
    }

    /** Sample data so the app can be tested without typing anything. */
    private static void loadSampleStudents() {
        if (studentsLoaded) {
            return;
        }
        students.add(new Student("Ahmed Mahmoud", "20230011", "CS-4"));
        students.add(new Student("Mariam Adel", "20230024", "CS-4"));
        students.add(new Student("Youssef Tarek", "20230037", "CS-4"));
        students.add(new Student("Nourhan Samir", "20230042", "CS-4"));
        students.add(new Student("Omar Khaled", "20230058", "CS-4"));
        students.add(new Student("Salma Hassan", "20230063", "CS-4"));
        students.add(new Student("Karim Fouad", "20230079", "CS-4"));
        students.add(new Student("Hana Mostafa", "20230085", "CS-4"));
        studentsLoaded = true;
    }
}
