package com.crm.service.impl;

import com.crm.dto.request.CreateStaffRequest;
import com.crm.dto.request.CreateStudentRequest;
import com.crm.dto.response.StaffResponse;
import com.crm.dto.response.StudentResponse;
import com.crm.entity.*;
import com.crm.exception.DuplicateEmailException;
import com.crm.exception.ResourceNotFoundException;
import com.crm.repository.StaffRepository;
import com.crm.repository.StudentRepository;
import com.crm.repository.UserRepository;
import com.crm.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final StaffRepository staffRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public StaffResponse createStaff(CreateStaffRequest request) {
        log.info("Creating staff with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.STAFF)
                .isActive(true)
                .build();
        userRepository.save(user);

        Staff staff = Staff.builder()
                .user(user)
                .designation(request.getDesignation())
                .build();
        staffRepository.save(staff);

        log.info("Staff created successfully with email: {}", request.getEmail());
        return mapToStaffResponse(staff);
    }

    @Override
    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        log.info("Creating student with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT)
                .isActive(true)
                .build();
        userRepository.save(user);

        Staff assignedStaff = null;
        if (request.getAssignedStaffId() != null) {
            assignedStaff = staffRepository.findById(request.getAssignedStaffId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Staff not found with id: " + request.getAssignedStaffId()));
        }

        Student student = Student.builder()
                .user(user)
                .course(request.getCourse())
                .department(request.getDepartment())
                .assignedStaff(assignedStaff)
                .build();
        studentRepository.save(student);

        log.info("Student created successfully with email: {}", request.getEmail());
        return mapToStudentResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponse> getAllStudents(Pageable pageable) {
        return studentRepository.findAll(pageable).map(this::mapToStudentResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StaffResponse> getAllStaff(Pageable pageable) {
        return staffRepository.findAll(pageable).map(this::mapToStaffResponse);
    }

    @Override
    @Transactional
    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setIsActive(false);
        userRepository.save(user);
        log.info("User deactivated: {}", userId);
    }

    @Override
    @Transactional
    public StudentResponse assignStaffToStudent(Long studentId, Long staffId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        student.setAssignedStaff(staff);
        studentRepository.save(student);
        log.info("Assigned staff {} to student {}", staffId, studentId);
        return mapToStudentResponse(student);
    }

    // ─── Mappers ────────────────────────────────────────────────────────────────

    private StaffResponse mapToStaffResponse(Staff staff) {
        int studentCount = staff.getAssignedStudents() != null
                ? staff.getAssignedStudents().size() : 0;
        return StaffResponse.builder()
                .id(staff.getId())
                .userId(staff.getUser().getId())
                .name(staff.getUser().getName())
                .email(staff.getUser().getEmail())
                .designation(staff.getDesignation())
                .isActive(staff.getUser().getIsActive())
                .assignedStudentCount(studentCount)
                .build();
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
