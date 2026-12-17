package com.eventflow.service.interfaces;

import com.eventflow.dto.request.OrganizerRequest;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.OrganizerResponse;
import java.util.List;

public interface OrganizerService {
    OrganizerResponse create(OrganizerRequest request);
    OrganizerResponse update(Long id, OrganizerRequest request);
    void delete(Long id);
    OrganizerResponse getById(Long id);
    List<OrganizerResponse> getAll();
    PageResponse<OrganizerResponse> getPage(int page, int size, String sortBy, String sortDirection, String keyword);
    OrganizerResponse getByEmail(String email);
}
