package com.school.attendance.controller;

import com.school.attendance.dto.DashboardResponse;
import com.school.attendance.dto.StudentAttendancePercentageResponse;
import com.school.attendance.dto.StudentRequest;
import com.school.attendance.model.Student;
import com.school.attendance.model.Teacher;
import com.school.attendance.service.AdminService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // ===============================
    // Add Teacher
    // ===============================
    @PostMapping("/teacher")
    public String addTeacher(@RequestBody Teacher teacher) {

        return adminService.addTeacher(teacher);

    }

    // ===============================
    // Add Student
    // ===============================
    @PostMapping("/student")
public Student addStudent(@RequestBody StudentRequest request){

    return adminService.addStudent(request);

}

    // ===============================
    // Student Attendance Percentage
    // ===============================
    @GetMapping("/student/{id}/percentage")
    public StudentAttendancePercentageResponse getStudentPercentage(@PathVariable Long id){

        return adminService.getStudentPercentage(id);

    }

    // ===============================
    // Admin Dashboard
    // ===============================
    @GetMapping("/dashboard")
    public DashboardResponse getDashboard(){

        return adminService.getDashboard();

    }

}