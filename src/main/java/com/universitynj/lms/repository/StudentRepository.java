package com.universitynj.lms.repository;

import com.universitynj.lms.entity.Student;
import com.universitynj.lms.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface StudentRepository
        extends JpaRepository<Student, Long>,
        JpaSpecificationExecutor<Student> {
    List<Student> findAllByGroups_Id(Long groupId);
}
