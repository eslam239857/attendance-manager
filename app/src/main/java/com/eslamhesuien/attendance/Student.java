package com.eslamhesuien.attendance;

/**
 * One student in the class.
 * This is a small model class: it only holds data and has no logic.
 */
public class Student {

    private final String name;
    private final String studentNumber;
    private final String group;

    public Student(String name, String studentNumber, String group) {
        this.name = name;
        this.studentNumber = studentNumber;
        this.group = group;
    }

    public String getName() {
        return name;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public String getGroup() {
        return group;
    }
}
