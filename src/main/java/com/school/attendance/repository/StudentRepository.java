package com.school.attendance.repository;

import com.school.attendance.dto.StudentRequest;
import com.school.attendance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findBySectionIdAndAcademicYearId(Long sectionId, Long academicYearId);
    boolean existsByRollNumberAndSectionIdAndAcademicYearId(Integer rollNumber, Long sectionId, Long academicYearId);

    long countBySectionIdAndAcademicYearId(Long sectionId, Long academicYearId);

    Student save(StudentRequest request);
}