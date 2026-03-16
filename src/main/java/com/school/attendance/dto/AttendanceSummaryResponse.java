package com.school.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AttendanceSummaryResponse {

    private long totalStrength;
    private long totalPresent;
    private long totalAbsent;

    private List<AbsentStudent> absentStudents;

    @Getter
    @AllArgsConstructor
    public static class AbsentStudent {

        private Integer rollNumber;
        private String name;
    }
}