package com.school.attendance.repository;

import com.school.attendance.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    boolean existsByStudentSectionIdAndDateAndAcademicYearId(
            Long sectionId,
            LocalDate date,
            Long academicYearId
    );

    long countByStudentSectionIdAndDateAndStatusAndAcademicYearId(
            Long sectionId,
            LocalDate date,
            String status,
            Long academicYearId
    );

    List<Attendance> findByStudentSectionIdAndDateAndStatusAndAcademicYearId(
            Long sectionId,
            LocalDate date,
            String status,
            Long academicYearId
    );

    long countByStudentId(Long studentId);

    long countByStudentIdAndStatus(Long studentId, String status);

    long countByDateAndStatus(LocalDate date,String status);
    long countByDate(LocalDate date);
}