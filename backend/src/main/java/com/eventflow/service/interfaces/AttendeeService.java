package com.eventflow.service.interfaces;

import com.eventflow.dto.request.AttendeeRequest;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.AttendeeResponse;
import java.util.List;

public interface AttendeeService {
    AttendeeResponse create(AttendeeRequest request);
    AttendeeResponse update(Long id, AttendeeRequest request);
    void delete(Long id);
    AttendeeResponse getById(Long id);
    List<AttendeeResponse> getAll();
    PageResponse<AttendeeResponse> getPage(int page, int size, String sortBy, String sortDirection, String keyword);
    AttendeeResponse getByEmail(String email);
}
