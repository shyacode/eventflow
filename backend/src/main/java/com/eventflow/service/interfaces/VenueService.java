package com.eventflow.service.interfaces;

import com.eventflow.dto.request.VenueRequest;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.VenueResponse;
import java.util.List;

public interface VenueService {
    VenueResponse create(VenueRequest request);
    VenueResponse update(Long id, VenueRequest request);
    void delete(Long id);
    VenueResponse getById(Long id);
    List<VenueResponse> getAll();
    PageResponse<VenueResponse> getPage(int page, int size, String sortBy, String sortDirection, String keyword);
    List<VenueResponse> getByLocation(String location);
}
