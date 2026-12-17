package com.eventflow.controller;

import com.eventflow.dto.request.EventRequest;
import com.eventflow.dto.response.EventResponse;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.enums.EventStatus;
import com.eventflow.service.interfaces.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
@Tag(name = "Events", description = "Manage and query events")
public class EventController {
    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create event")
    public EventResponse create(@Valid @RequestBody EventRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "List all events")
    public List<EventResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/page")
    @Operation(summary = "List events with pagination, sorting and optional filters")
    public PageResponse<EventResponse> getPage(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(defaultValue = "eventDate") String sortBy,
                                               @RequestParam(defaultValue = "asc") String sortDirection,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) EventStatus status,
                                               @RequestParam(required = false) String category) {
        return service.getPage(page, size, sortBy, sortDirection, keyword, status, category);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get event by id")
    public EventResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update event")
    public EventResponse update(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete event (refused while it has active registrations)")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/organizer/{organizerId}")
    @Operation(summary = "Events by organizer")
    public List<EventResponse> byOrganizer(@PathVariable Long organizerId) {
        return service.getByOrganizer(organizerId);
    }

    @GetMapping("/venue/{venueId}")
    @Operation(summary = "Events by venue")
    public List<EventResponse> byVenue(@PathVariable Long venueId) {
        return service.getByVenue(venueId);
    }

    @GetMapping("/attendee/{attendeeId}")
    @Operation(summary = "Events an attendee is confirmed for")
    public List<EventResponse> byAttendee(@PathVariable Long attendeeId) {
        return service.getByAttendee(attendeeId);
    }

    @GetMapping("/location/{location}")
    @Operation(summary = "Events by venue location (partial match)")
    public List<EventResponse> byLocation(@PathVariable String location) {
        return service.getByLocation(location);
    }

    @GetMapping("/search")
    @Operation(summary = "Search title, description and category")
    public List<EventResponse> search(@RequestParam String keyword) {
        return service.search(keyword);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Events by status")
    public List<EventResponse> byStatus(@PathVariable EventStatus status) {
        return service.getByStatus(status);
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Events by category")
    public List<EventResponse> byCategory(@PathVariable String category) {
        return service.getByCategory(category);
    }

    @GetMapping("/categories")
    @Operation(summary = "Distinct categories in use")
    public List<String> categories() {
        return service.getCategories();
    }
}
