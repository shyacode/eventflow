package com.eventflow.service.implementations;

import com.eventflow.dto.request.AttendeeRequest;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.AttendeeResponse;
import com.eventflow.entity.Attendee;
import com.eventflow.enums.RegistrationStatus;
import com.eventflow.exception.BusinessRuleViolationException;
import com.eventflow.exception.DuplicateResourceException;
import com.eventflow.exception.ResourceNotFoundException;
import com.eventflow.repository.RegistrationRepository;
import com.eventflow.mapper.AttendeeMapper;
import com.eventflow.repository.AttendeeRepository;
import com.eventflow.service.PageSupport;
import com.eventflow.service.interfaces.AttendeeService;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AttendeeServiceImpl implements AttendeeService {
    private static final Set<String> SORTABLE = Set.of("id", "name", "email", "contact", "createdAt");

    private final AttendeeRepository repository;
    private final RegistrationRepository registrations;
    private final AttendeeMapper mapper;

    public AttendeeServiceImpl(AttendeeRepository repository, RegistrationRepository registrations,
                               AttendeeMapper mapper) {
        this.repository = repository;
        this.registrations = registrations;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public AttendeeResponse create(AttendeeRequest request) {
        Attendee entity = new Attendee();
        ensureEmailFree(request.email(), null);
        mapper.apply(request, entity);
        return mapper.toResponse(repository.saveAndFlush(entity), 0);
    }

    @Override
    @Transactional
    public AttendeeResponse update(Long id, AttendeeRequest request) {
        Attendee entity = find(id);
        ensureEmailFree(request.email(), id);
        mapper.apply(request, entity);
        return toResponses(List.of(repository.saveAndFlush(entity))).get(0);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Attendee entity = find(id);
        if (registrations.existsByAttendeeIdAndStatusIn(id,
                List.of(RegistrationStatus.CONFIRMED, RegistrationStatus.WAITLISTED))) {
            throw new BusinessRuleViolationException(
                    "This attendee has active registrations. Cancel them before deleting.");
        }
        registrations.deleteByAttendeeId(id);
        repository.delete(entity);
    }

    @Override
    public AttendeeResponse getById(Long id) {
        return toResponses(List.of(find(id))).get(0);
    }

    @Override
    public List<AttendeeResponse> getAll() {
        return toResponses(repository.findAll(Sort.by("name", "id")));
    }

    @Override
    public PageResponse<AttendeeResponse> getPage(int page, int size, String sortBy, String sortDirection, String keyword) {
        var pageable = PageSupport.pageable(page, size, sortBy, sortDirection, SORTABLE);
        return PageResponse.of(repository.search(PageSupport.likePattern(keyword), pageable), this::toResponses);
    }

    @Override
    public AttendeeResponse getByEmail(String email) {
        return repository.findByEmailIgnoreCase(email.trim())
                .map(a -> toResponses(List.of(a)).get(0))
                .orElseThrow(() -> new ResourceNotFoundException("Attendee not found with email " + email));
    }

    private void ensureEmailFree(String email, Long ownId) {
        repository.findByEmailIgnoreCase(email.trim())
                .filter(a -> !a.getId().equals(ownId))
                .ifPresent(a -> {
                    throw new DuplicateResourceException("An attendee with this email already exists");
                });
    }

    private List<AttendeeResponse> toResponses(List<Attendee> items) {
        if (items.isEmpty()) return List.of();
        Map<Long, Long> counts = PageSupport.toMap(registrations.countByAttendeeIds(items.stream().map(Attendee::getId).toList(), RegistrationStatus.CONFIRMED));
        return items.stream().map(i -> mapper.toResponse(i, counts.getOrDefault(i.getId(), 0L))).toList();
    }

    private Attendee find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendee not found with id " + id));
    }
}
