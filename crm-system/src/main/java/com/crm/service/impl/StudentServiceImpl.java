package com.crm.service.impl;

import com.crm.dto.response.StudentResponse;
import com.crm.entity.Student;
import com.crm.entity.User;
import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.StudentRepository;
import com.crm.repository.UserRepository;
import com.crm.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getOwnProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        Student student = studentRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for: " + email));

        log.debug("Student {} fetched own profile", email);
        return mapToStudentResponse(student);
    }

    private StudentResponse mapToStudentResponse(Student student) {
        String staffName = student.getAssignedStaff() != null
                ? student.getAssignedStaff().getUser().getName() : null;
        Long staffId = student.getAssignedStaff() != null
                ? student.getAssignedStaff().getId() : null;
        return StudentResponse.builder()
                .id(student.getId())
                .userId(student.getUser().getId())
                .name(student.getUser().getName())
                .email(student.getUser().getEmail())
                .course(student.getCourse())
                .department(student.getDepartment())
                .assignedStaffName(staffName)
                .assignedStaffId(staffId)
                .isActive(student.getUser().getIsActive())
                .build();
    }
}
