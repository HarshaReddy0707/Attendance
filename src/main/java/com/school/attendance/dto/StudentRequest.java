package com.school.attendance.dto;

import com.school.attendance.model.AcademicYear;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentRequest {

    private String name;

    private Integer rollNumber;

    private Long classId;

    private Long sectionId;

    public void setAcademicYear(AcademicYear activeYear) {
        
        throw new UnsupportedOperationException("Unimplemented method 'setAcademicYear'");
    }

}