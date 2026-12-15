package com.universitynj.lms.repository;

import com.universitynj.lms.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TeacherRepository
        extends JpaRepository<Teacher, Long>,
        JpaSpecificationExecutor<Teacher> {

}
