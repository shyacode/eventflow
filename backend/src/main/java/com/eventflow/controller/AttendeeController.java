package com.eventflow.controller;

import com.eventflow.dto.request.AttendeeRequest;
import com.eventflow.dto.response.EventResponse;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.AttendeeResponse;
import com.eventflow.service.interfaces.EventService;
import com.eventflow.service.interfaces.AttendeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendees")
@Tag(name = "Attendees", description = "Manage attendees")
public class AttendeeController {
    private final AttendeeService service;
    private final EventService eventService;

    public AttendeeController(AttendeeService service, EventService eventService) {
        this.service = service;
        this.eventService = eventService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create attendee")
    public AttendeeResponse create(@Valid @RequestBody AttendeeRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "List all attendees")
    public List<AttendeeResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/page")
    @Operation(summary = "List attendees with pagination, sorting and search")
    public PageResponse<AttendeeResponse> getPage(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(defaultValue = "name") String sortBy,
                                        @RequestParam(defaultValue = "asc") String sortDirection,
                                        @RequestParam(required = false) String keyword) {
        return service.getPage(page, size, sortBy, sortDirection, keyword);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get attendee by id")
    public AttendeeResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update attendee")
    public AttendeeResponse update(@PathVariable Long id, @Valid @RequestBody AttendeeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete attendee")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Find an attendee by email")
    public AttendeeResponse getByEmail(@PathVariable String email) {
        return service.getByEmail(email);
    }

    @GetMapping("/{id}/events")
    @Operation(summary = "List events for this attendee")
    public List<EventResponse> getEvents(@PathVariable Long id) {
        return eventService.getByAttendee(id);
    }
}
