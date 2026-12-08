package com.studentmanagement.model;

import java.util.Locale;

/** Student domain model. Inherits common person details. */
public class Student extends Person {
    private String studentId;
    private String course;
    private double marks;

    public Student(String studentId, String name, int age, String email,
                   String phoneNumber, String course, double marks) {
        super(name, age, email, phoneNumber);
        setStudentId(studentId);
        setCourse(course);
        setMarks(marks);
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) {
        if (studentId == null || !studentId.matches("[A-Za-z0-9_-]{2,20}"))
            throw new IllegalArgumentException("Student ID must be 2-20 letters, digits, '_' or '-'.");
        this.studentId = studentId.trim();
    }

    public String getCourse() { return course; }
    public void setCourse(String course) {
        if (course == null || course.isBlank()) throw new IllegalArgumentException("Course cannot be empty.");
        this.course = course.trim();
    }

    public double getMarks() { return marks; }
    public void setMarks(double marks) {
        if (!Double.isFinite(marks) || marks < 0 || marks > 100)
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        this.marks = marks;
    }

    @Override
    public String getDisplayName() { return getName() + " (" + studentId + ")"; }

    /** Polymorphic override used for readable student summaries. */
    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "%-12s %-20s %-5d %-28s %-16s %-18s %6.2f",
                studentId, getName(), getAge(), getEmail(), getPhoneNumber(), course, marks);
    }

    /** Seven-field, tab-separated storage format with Base64 text fields. */
    public String toFileRecord() {
        return String.join("\t", studentId, encode(getName()), Integer.toString(getAge()),
                encode(getEmail()), encode(getPhoneNumber()), encode(course), Double.toString(marks));
    }

    public static Student fromFileRecord(String line) {
        String[] fields = line.split("\\t", -1);
        if (fields.length != 7) throw new IllegalArgumentException("Invalid student record.");
        return new Student(fields[0], decode(fields[1]), Integer.parseInt(fields[2]),
                decode(fields[3]), decode(fields[4]), decode(fields[5]), Double.parseDouble(fields[6]));
    }

    private static String encode(String value) {
        return java.util.Base64.getEncoder().encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(java.util.Base64.getDecoder().decode(value), java.nio.charset.StandardCharsets.UTF_8);
    }
}
