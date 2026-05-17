package com.school.attendance.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentRequest {

    private String name;

    private Integer rollNumber;

    private Long classId;

    private Long sectionId;

}