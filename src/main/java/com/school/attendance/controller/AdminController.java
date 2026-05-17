package com.school.attendance.controller;

import com.school.attendance.dto.DashboardResponse;
import com.school.attendance.dto.StudentAttendancePercentageResponse;
import com.school.attendance.dto.StudentRequest;
import com.school.attendance.model.Student;
import com.school.attendance.model.Teacher;
import com.school.attendance.service.AdminService;
import com.school.attendance.repository.SectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private SectionRepository sectionRepository;

    @PostMapping("/teacher")
    public String addTeacher(@RequestBody Teacher teacher) {
        return adminService.addTeacher(teacher);
    }

    // 🔹 IKKADA MARCHAAM: Patha method delete chesi, kotha validation method pettam
    @PostMapping("/student")
    public ResponseEntity<?> addStudent(@RequestBody StudentRequest request) {
        try {
            Student savedStudent = adminService.addStudent(request);
            return ResponseEntity.ok(savedStudent); // Success aithe student data istham
        } catch (RuntimeException e) {
            // Error vasthe, aa error message ni 400 Bad Request tho pamputham
            return ResponseEntity.badRequest().body(e.getMessage()); 
        }
    }

    @GetMapping("/percentage/{studentId}")
    public StudentAttendancePercentageResponse getStudentPercentage(@PathVariable Long studentId) {
        return adminService.getStudentPercentage(studentId);
    }

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return adminService.getDashboard();
    }

    // 🔹 Dropdown kosam Classes & Sections list
    @GetMapping("/sections-list")
    public List<Map<String, Object>> getSectionsList() {
        List<com.school.attendance.model.Section> sections = sectionRepository.findAll();
        List<Map<String, Object>> response = new ArrayList<>();
        
        for (com.school.attendance.model.Section sec : sections) {
            Map<String, Object> map = new HashMap<>();
            map.put("sectionId", sec.getId());
            map.put("classId", sec.getSchoolClass().getId());
            map.put("displayName", "Class " + sec.getSchoolClass().getClassName() + " - Section " + sec.getSectionName());
            response.add(map);
        }
        return response;
    }
}