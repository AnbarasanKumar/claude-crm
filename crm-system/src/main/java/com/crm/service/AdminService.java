package com.crm.service;

import com.crm.dto.request.CreateStaffRequest;
import com.crm.dto.request.CreateStudentRequest;
import com.crm.dto.response.StaffResponse;
import com.crm.dto.response.StudentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminService {
    StaffResponse createStaff(CreateStaffRequest request);
    StudentResponse createStudent(CreateStudentRequest request);
    Page<StudentResponse> getAllStudents(Pageable pageable);
    Page<StaffResponse> getAllStaff(Pageable pageable);
    void deactivateUser(Long userId);
    StudentResponse assignStaffToStudent(Long studentId, Long staffId);
}
