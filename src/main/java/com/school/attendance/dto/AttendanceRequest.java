package com.school.attendance.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class AttendanceRequest {

    private Long sectionId;
    private LocalDate date;

    private List<StudentAttendance> attendanceList;

    @Getter
    @Setter
    public static class StudentAttendance {

        private Long studentId;
        private String status; // P or A
    }
}