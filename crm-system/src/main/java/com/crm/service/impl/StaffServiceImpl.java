package com.crm.service.impl;

import com.crm.dto.request.UpdateStudentRequest;
import com.crm.dto.response.StudentResponse;
import com.crm.entity.Staff;
import com.crm.entity.Student;
import com.crm.entity.User;
import com.crm.exception.ResourceNotFoundException;
import com.crm.exception.UnauthorizedException;
import com.crm.repository.StaffRepository;
import com.crm.repository.StudentRepository;
import com.crm.repository.UserRepository;
import com.crm.service.StaffService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StaffServiceImpl implements StaffService {

    private final StaffRepository staffRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponse> getAssignedStudents(String staffEmail, Pageable pageable) {
        Staff staff = getStaffByEmail(staffEmail);
        return studentRepository.findByAssignedStaff(staff, pageable)
                .map(this::mapToStudentResponse);
    }

    @Override
    @Transactional
    public StudentResponse updateStudentAcademicData(Long studentId, UpdateStudentRequest request, String staffEmail) {
        Staff staff = getStaffByEmail(staffEmail);

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        // Ownership check: staff can only update their own assigned students
        if (student.getAssignedStaff() == null ||
                !student.getAssignedStaff().getId().equals(staff.getId())) {
            log.warn("Staff {} attempted to update student {} not assigned to them", staffEmail, studentId);
            throw new UnauthorizedException("You are not authorized to update this student's data.");
        }

        student.setCourse(request.getCourse());
        student.setDepartment(request.getDepartment());
        studentRepository.save(student);

        log.info("Staff {} updated academic data for student {}", staffEmail, studentId);
        return mapToStudentResponse(student);
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    private Staff getStaffByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
        return staffRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found for: " + email));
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
