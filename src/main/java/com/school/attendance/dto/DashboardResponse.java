package com.school.attendance.dto;

public class DashboardResponse {

    private long totalStudents;
    private long totalTeachers;
    private long todayPresent;
    private long todayAbsent;

    public DashboardResponse(long totalStudents,long totalTeachers,long todayPresent,long todayAbsent){
        this.totalStudents=totalStudents;
        this.totalTeachers=totalTeachers;
        this.todayPresent=todayPresent;
        this.todayAbsent=todayAbsent;
    }

    public long getTotalStudents(){ return totalStudents; }
    public long getTotalTeachers(){ return totalTeachers; }
    public long getTodayPresent(){ return todayPresent; }
    public long getTodayAbsent(){ return todayAbsent; }
}