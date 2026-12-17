package com.eventflow.service.interfaces;

import com.eventflow.dto.request.EventRequest;
import com.eventflow.dto.response.EventResponse;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.enums.EventStatus;
import java.util.List;

public interface EventService {
    EventResponse create(EventRequest request);
    EventResponse update(Long id, EventRequest request);
    void delete(Long id);
    EventResponse getById(Long id);
    List<EventResponse> getAll();
    PageResponse<EventResponse> getPage(int page, int size, String sortBy, String sortDirection,
                                        String keyword, EventStatus status, String category);
    List<EventResponse> getByOrganizer(Long organizerId);
    List<EventResponse> getByVenue(Long venueId);
    List<EventResponse> getByAttendee(Long attendeeId);
    List<EventResponse> getByLocation(String location);
    List<EventResponse> search(String keyword);
    List<EventResponse> getByStatus(EventStatus status);
    List<EventResponse> getByCategory(String category);
    List<String> getCategories();
}
