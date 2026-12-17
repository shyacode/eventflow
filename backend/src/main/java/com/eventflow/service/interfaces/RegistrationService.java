package com.eventflow.service.interfaces;

import com.eventflow.dto.request.RegistrationRequest;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.RegistrationResponse;
import com.eventflow.enums.RegistrationStatus;

public interface RegistrationService {
    RegistrationResponse register(RegistrationRequest request);
    RegistrationResponse getById(Long id);
    PageResponse<RegistrationResponse> getPage(Long eventId, Long attendeeId, RegistrationStatus status, String keyword,
                                               int page, int size, String sortBy, String sortDirection);
    RegistrationResponse cancel(Long id);
    void delete(Long id);
}
