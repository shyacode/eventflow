package com.eventflow.controller;

import com.eventflow.dto.request.VenueRequest;
import com.eventflow.dto.response.EventResponse;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.VenueResponse;
import com.eventflow.service.interfaces.EventService;
import com.eventflow.service.interfaces.VenueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/venues")
@Tag(name = "Venues", description = "Manage venues")
public class VenueController {
    private final VenueService service;
    private final EventService eventService;

    public VenueController(VenueService service, EventService eventService) {
        this.service = service;
        this.eventService = eventService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create venue")
    public VenueResponse create(@Valid @RequestBody VenueRequest request) {
        return service.create(request);
    }

    @GetMapping
    @Operation(summary = "List all venues")
    public List<VenueResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/page")
    @Operation(summary = "List venues with pagination, sorting and search")
    public PageResponse<VenueResponse> getPage(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(defaultValue = "name") String sortBy,
                                        @RequestParam(defaultValue = "asc") String sortDirection,
                                        @RequestParam(required = false) String keyword) {
        return service.getPage(page, size, sortBy, sortDirection, keyword);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get venue by id")
    public VenueResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update venue")
    public VenueResponse update(@PathVariable Long id, @Valid @RequestBody VenueRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete venue")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/location/{location}")
    @Operation(summary = "Find venues by location (partial match)")
    public List<VenueResponse> getByLocation(@PathVariable String location) {
        return service.getByLocation(location);
    }

    @GetMapping("/{id}/events")
    @Operation(summary = "List events for this venue")
    public List<EventResponse> getEvents(@PathVariable Long id) {
        return eventService.getByVenue(id);
    }
}
