package com.eventflow.controller;

import com.eventflow.dto.request.OrganizerRequest;
import com.eventflow.dto.response.EventResponse;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.OrganizerResponse;
import com.eventflow.service.interfaces.EventService;
import com.eventflow.service.interfaces.OrganizerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/organizers")
@Tag(name = "Organizers", description = "Manage organizers")
public class OrganizerController {
    private final OrganizerService service;
    private final EventService eventService;

    public OrganizerController(OrganizerService service, EventService eventService) {
        this.service = service;
        this.eventService = eventService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create organizer")
    public OrganizerResponse create(@Valid @RequestBody OrganizerRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "List all organizers")
    public List<OrganizerResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/page")
    @Operation(summary = "List organizers with pagination, sorting and search")
    public PageResponse<OrganizerResponse> getPage(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(defaultValue = "name") String sortBy,
                                        @RequestParam(defaultValue = "asc") String sortDirection,
                                        @RequestParam(required = false) String keyword) {
        return service.getPage(page, size, sortBy, sortDirection, keyword);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get organizer by id")
    public OrganizerResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update organizer")
    public OrganizerResponse update(@PathVariable Long id, @Valid @RequestBody OrganizerRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete organizer")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Find an organizer by email")
    public OrganizerResponse getByEmail(@PathVariable String email) {
        return service.getByEmail(email);
    }

    @GetMapping("/{id}/events")
    @Operation(summary = "List events for this organizer")
    public List<EventResponse> getEvents(@PathVariable Long id) {
        return eventService.getByOrganizer(id);
    }
}
