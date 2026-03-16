package com.school.attendance.service;

import com.school.attendance.dto.*;
import com.school.attendance.model.*;
import com.school.attendance.repository.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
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

    // 🔹 Submit Attendance
    public AttendanceSummaryResponse submitAttendance(AttendanceRequest request) {

        AcademicYear activeYear = academicYearRepository
                .findByActiveTrue()
                .orElseThrow(() -> new RuntimeException("No active academic year"));

        Long academicYearId = activeYear.getId();
        Long sectionId = request.getSectionId();
        LocalDate date = request.getDate();

        // Check if already submitted
        if (!attendanceRepository
                .findByStudentSectionIdAndDateAndStatusAndAcademicYearId(
                        sectionId, date, "P", academicYearId
                ).isEmpty()) {

            throw new RuntimeException("Attendance already submitted for this date");
        }

        // Save attendance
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

        // Calculate summary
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
}