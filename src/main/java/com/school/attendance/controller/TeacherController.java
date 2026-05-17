package com.school.attendance.controller;

import com.school.attendance.dto.AttendanceRequest;
import com.school.attendance.dto.AttendanceSummaryResponse;
import com.school.attendance.dto.StudentResponse;
import com.school.attendance.service.TeacherService;
import com.school.attendance.repository.SectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/teacher")
@CrossOrigin(origins = "*")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private SectionRepository sectionRepository;

    @GetMapping("/students")
    public List<StudentResponse> getStudents(@RequestParam Long sectionId) {
        return teacherService.getStudents(sectionId);
    }

    @PostMapping("/attendance")
    public AttendanceSummaryResponse submitAttendance(@RequestBody AttendanceRequest request) {
        return teacherService.submitAttendance(request);
    }

    @GetMapping("/attendance")
    public Map<Long, String> getAttendanceRecord(
            @RequestParam Long sectionId, 
            @RequestParam String date) {
        return teacherService.getAttendanceRecord(sectionId, LocalDate.parse(date));
    }

    // 🔹 Kotha API: Teacher Dropdown kosam Classes & Sections list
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