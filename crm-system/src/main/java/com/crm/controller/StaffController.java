package com.crm.controller;

import com.crm.dto.request.UpdateStudentRequest;
import com.crm.dto.response.ApiResponse;
import com.crm.dto.response.StudentResponse;
import com.crm.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/staff")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('STAFF')")
public class StaffController {

    private final StaffService staffService;

    @GetMapping("/students")
    public ResponseEntity<ApiResponse<Page<StudentResponse>>> getMyStudents(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<StudentResponse> students = staffService.getAssignedStudents(
                userDetails.getUsername(), pageable);
        return ResponseEntity.ok(ApiResponse.success("Assigned students fetched", students));
    }

    @PutMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(
            @PathVariable Long studentId,
            @Valid @RequestBody UpdateStudentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        StudentResponse response = staffService.updateStudentAcademicData(
                studentId, request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Student updated successfully", response));
    }
}
