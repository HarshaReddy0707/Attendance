package com.school.attendance.repository;

import com.school.attendance.model.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SectionRepository extends JpaRepository<Section,Long> {

    List<Section> findBySchoolClassId(Long classId);

}