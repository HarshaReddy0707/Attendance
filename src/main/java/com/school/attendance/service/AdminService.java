package com.school.attendance.service;

import com.school.attendance.dto.DashboardResponse;
import com.school.attendance.dto.StudentAttendancePercentageResponse;
import com.school.attendance.dto.StudentRequest;
import com.school.attendance.model.AcademicYear;
import com.school.attendance.model.Section;
import com.school.attendance.model.Student;
import com.school.attendance.model.Teacher;
import com.school.attendance.repository.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AcademicYearRepository academicYearRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private SectionRepository sectionRepository;

    // ===============================
    // Add Teacher
    // ===============================
    public String addTeacher(Teacher teacher) {

        Optional<Teacher> existingTeacher =
                teacherRepository.findByMobile(teacher.getMobile());

        if (existingTeacher.isPresent()) {
            return "Teacher with this mobile already exists";
        }

        teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));
        teacher.setRole("ROLE_TEACHER");
        teacher.setActive(true);

        teacherRepository.save(teacher);

        return "Teacher added successfully";
    }

    // ===============================
    // Add Student (With Roll Number Validation)
    // ===============================
    public Student addStudent(StudentRequest request){

        AcademicYear activeYear = academicYearRepository
                .findByActiveTrue()
                .orElseThrow(() -> new RuntimeException("No active academic year"));

        // 🔹 1. Roll Number Validation: Already exist ayyindo ledo check chesthunnam
        boolean isRollNoTaken = studentRepository.existsByRollNumberAndSectionIdAndAcademicYearId(
                request.getRollNumber(),
                request.getSectionId(),
                activeYear.getId()
        );

        if (isRollNoTaken) {
            // Roll number already unte ee error throw chestham
            throw new RuntimeException("This Roll Number is already assigned in this Section!");
        }

        // 🔹 2. Anni correct ga unte Student ni save chestham
        com.school.attendance.model.Class schoolClass = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        Section section = sectionRepository.findById(request.getSectionId())
                .orElseThrow(() -> new RuntimeException("Section not found"));

        Student student = new Student();
        student.setName(request.getName());
        student.setRollNumber(request.getRollNumber());
        student.setSchoolClass(schoolClass);
        student.setSection(section);
        student.setAcademicYear(activeYear);

        return studentRepository.save(student);
    }

    // ===============================
    // Student Attendance Percentage
    // ===============================
    public StudentAttendancePercentageResponse getStudentPercentage(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        long totalDays = attendanceRepository.countByStudentId(studentId);

        long presentDays = attendanceRepository
                .countByStudentIdAndStatus(studentId,"P");

        double percentage = 0;

        if (totalDays > 0) {
            percentage = Math.round((presentDays * 100.0 / totalDays) * 100.0) / 100.0;
        }

        return new StudentAttendancePercentageResponse(
                student.getName(),
                totalDays,
                presentDays,
                percentage
        );
    }

    // ===============================
    // Admin Dashboard
    // ===============================
    public DashboardResponse getDashboard(){

        long totalStudents = studentRepository.count();

        long totalTeachers = teacherRepository.count();

        LocalDate today = LocalDate.now();

        long present = attendanceRepository.countByDateAndStatus(today,"P");

        long totalToday = attendanceRepository.countByDate(today);

        long absent = totalToday - present;

        return new DashboardResponse(
                totalStudents,
                totalTeachers,
                present,
                absent
        );
    }
}