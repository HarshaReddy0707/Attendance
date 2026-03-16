package com.school.attendance.controller;

import com.school.attendance.dto.AttendanceRequest;
import com.school.attendance.dto.AttendanceSummaryResponse;
import com.school.attendance.dto.StudentResponse;
import com.school.attendance.service.TeacherService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teacher")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    // Get Students
    @GetMapping("/students")
    public List<StudentResponse> getStudents(@RequestParam Long sectionId) {
        return teacherService.getStudents(sectionId);
    }

    // Submit Attendance
    @PostMapping("/attendance")
    public AttendanceSummaryResponse submitAttendance(
            @RequestBody AttendanceRequest request) {

        return teacherService.submitAttendance(request);
    }
}