package com.crm.service;

import com.crm.dto.request.UpdateStudentRequest;
import com.crm.dto.response.StudentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StaffService {
    Page<StudentResponse> getAssignedStudents(String staffEmail, Pageable pageable);
    StudentResponse updateStudentAcademicData(Long studentId, UpdateStudentRequest request, String staffEmail);
}
