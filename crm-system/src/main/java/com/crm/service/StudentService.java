package com.crm.service;

import com.crm.dto.response.StudentResponse;

public interface StudentService {
    StudentResponse getOwnProfile(String email);
}
