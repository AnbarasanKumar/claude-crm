package com.crm.repository;

import com.crm.entity.Staff;
import com.crm.entity.Student;
import com.crm.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser(User user);
    Optional<Student> findByUserId(Long userId);
    Page<Student> findByAssignedStaff(Staff staff, Pageable pageable);
    Page<Student> findAll(Pageable pageable);
}
