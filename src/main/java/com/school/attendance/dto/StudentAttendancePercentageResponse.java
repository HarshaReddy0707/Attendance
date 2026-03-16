package com.school.attendance.dto;

public class StudentAttendancePercentageResponse {

    private String studentName;
    private long totalDays;
    private long presentDays;
    private double percentage;

    public StudentAttendancePercentageResponse(String studentName,
                                               long totalDays,
                                               long presentDays,
                                               double percentage) {
        this.studentName = studentName;
        this.totalDays = totalDays;
        this.presentDays = presentDays;
        this.percentage = percentage;
    }

    public String getStudentName() { return studentName; }
    public long getTotalDays() { return totalDays; }
    public long getPresentDays() { return presentDays; }
    public double getPercentage() { return percentage; }
}