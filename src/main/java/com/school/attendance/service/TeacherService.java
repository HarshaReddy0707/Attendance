package com.school.attendance.service;

import com.school.attendance.dto.*;
import com.school.attendance.model.*;
import com.school.attendance.repository.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class TeacherService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private AcademicYearRepository academicYearRepository;

    // 🔹 Get students by section
    public List<StudentResponse> getStudents(Long sectionId) {

        AcademicYear activeYear = academicYearRepository
                .findByActiveTrue()
                .orElseThrow(() -> new RuntimeException("No active academic year"));

        List<Student> students = studentRepository
                .findBySectionIdAndAcademicYearId(sectionId, activeYear.getId());

        return students.stream()
                .map(s -> new StudentResponse(
                        s.getId(),
                        s.getRollNumber(),
                        s.getName()
                ))
                .collect(Collectors.toList());
    }

    // 🔹 Submit or Update Attendance
    @Transactional
    public AttendanceSummaryResponse submitAttendance(AttendanceRequest request) {

        AcademicYear activeYear = academicYearRepository
                .findByActiveTrue()
                .orElseThrow(() -> new RuntimeException("No active academic year"));

        Long academicYearId = activeYear.getId();
        Long sectionId = request.getSectionId();
        LocalDate date = request.getDate();

        // 1. Paatha attendance records emaina unte techukundam
        List<Attendance> existingPresent = attendanceRepository
                .findByStudentSectionIdAndDateAndStatusAndAcademicYearId(
                        sectionId, date, "P", academicYearId
                );
        List<Attendance> existingAbsent = attendanceRepository
                .findByStudentSectionIdAndDateAndStatusAndAcademicYearId(
                        sectionId, date, "A", academicYearId
                );

        // 2. Paatha records ni delete cheseddam
        attendanceRepository.deleteAll(existingPresent);
        attendanceRepository.deleteAll(existingAbsent);
        
        // 🔹 IDI KOTHA LINE: Hibernate ni force chesi ippude DB nunchi delete chesela chesthundi
        attendanceRepository.flush(); 

        // 3. Kotha attendance ni save cheddam
        for (AttendanceRequest.StudentAttendance sa : request.getAttendanceList()) {

            Student student = new Student();
            student.setId(sa.getStudentId());

            Attendance attendance = new Attendance();
            attendance.setStudent(student);
            attendance.setDate(date);
            attendance.setStatus(sa.getStatus());
            attendance.setAcademicYear(activeYear);

            attendanceRepository.save(attendance);
        }
        

        // 4. Calculate summary
        long totalStrength = studentRepository
                .countBySectionIdAndAcademicYearId(sectionId, academicYearId);

        long totalPresent = attendanceRepository
                .countByStudentSectionIdAndDateAndStatusAndAcademicYearId(
                        sectionId, date, "P", academicYearId
                );

        long totalAbsent = totalStrength - totalPresent;

        List<Attendance> absentRecords = attendanceRepository
                .findByStudentSectionIdAndDateAndStatusAndAcademicYearId(
                        sectionId, date, "A", academicYearId
                );

        List<AttendanceSummaryResponse.AbsentStudent> absentStudents =
                absentRecords.stream()
                        .map(a -> new AttendanceSummaryResponse.AbsentStudent(
                                a.getStudent().getRollNumber(),
                                a.getStudent().getName()
                        ))
                        .collect(Collectors.toList());

        return new AttendanceSummaryResponse(
                totalStrength,
                totalPresent,
                totalAbsent,
                absentStudents
        );
    }

    // 🔹 Get Today's Attendance Record (Idi Actual Logic!)
    public Map<Long, String> getAttendanceRecord(Long sectionId, LocalDate date) {
        AcademicYear activeYear = academicYearRepository.findByActiveTrue()
                .orElseThrow(() -> new RuntimeException("No active academic year"));

        // Eroju unna P (Present) and A (Absent) records ni database nunchi thechukundam
        List<Attendance> present = attendanceRepository
                .findByStudentSectionIdAndDateAndStatusAndAcademicYearId(sectionId, date, "P", activeYear.getId());
        List<Attendance> absent = attendanceRepository
                .findByStudentSectionIdAndDateAndStatusAndAcademicYearId(sectionId, date, "A", activeYear.getId());

        // Frontend ki pampadaniki oka Map (Dictionary) laaga ready cheddam
        Map<Long, String> attendanceMap = new HashMap<>();
        present.forEach(a -> attendanceMap.put(a.getStudent().getId(), "P"));
        absent.forEach(a -> attendanceMap.put(a.getStudent().getId(), "A"));

        return attendanceMap;
    }
}