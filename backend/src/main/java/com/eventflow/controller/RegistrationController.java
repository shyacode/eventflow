package com.eventflow.controller;

import com.eventflow.dto.request.RegistrationRequest;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.RegistrationResponse;
import com.eventflow.enums.RegistrationStatus;
import com.eventflow.service.interfaces.RegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registrations")
@Tag(name = "Registrations", description = "Sign attendees up for events")
public class RegistrationController {
    private final RegistrationService service;

    public RegistrationController(RegistrationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register an attendee (waitlisted when the event is full)")
    public RegistrationResponse register(@Valid @RequestBody RegistrationRequest request) {
        return service.register(request);
    }

    @GetMapping
    @Operation(summary = "List registrations (paginated, filterable)")
    public PageResponse<RegistrationResponse> getAll(@RequestParam(required = false) RegistrationStatus status,
                                                     @RequestParam(required = false) String keyword,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int size,
                                                     @RequestParam(defaultValue = "registeredAt") String sortBy,
                                                     @RequestParam(defaultValue = "desc") String sortDirection) {
        return service.getPage(null, null, status, keyword, page, size, sortBy, sortDirection);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get registration by id")
    public RegistrationResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/event/{eventId}")
    @Operation(summary = "Registrations for an event (paginated)")
    public PageResponse<RegistrationResponse> byEvent(@PathVariable Long eventId,
                                                      @RequestParam(required = false) RegistrationStatus status,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "10") int size) {
        return service.getPage(eventId, null, status, null, page, size, "registeredAt", "asc");
    }

    @GetMapping("/attendee/{attendeeId}")
    @Operation(summary = "Registrations of an attendee (paginated)")
    public PageResponse<RegistrationResponse> byAttendee(@PathVariable Long attendeeId,
                                                         @RequestParam(required = false) RegistrationStatus status,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size) {
        return service.getPage(null, attendeeId, status, null, page, size, "registeredAt", "desc");
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel a registration and promote the next waitlisted attendee")
    public RegistrationResponse cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a cancelled registration")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
