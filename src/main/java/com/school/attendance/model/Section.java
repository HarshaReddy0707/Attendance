package com.school.attendance.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="sections")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="section_name")
    private String sectionName;

    @ManyToOne
    @JoinColumn(name="class_id")
    private Class schoolClass;
}