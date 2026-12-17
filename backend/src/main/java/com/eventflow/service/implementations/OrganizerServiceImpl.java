package com.eventflow.service.implementations;

import com.eventflow.dto.request.OrganizerRequest;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.OrganizerResponse;
import com.eventflow.entity.Organizer;
import com.eventflow.exception.BusinessRuleViolationException;
import com.eventflow.exception.DuplicateResourceException;
import com.eventflow.exception.ResourceNotFoundException;
import com.eventflow.repository.EventRepository;
import com.eventflow.mapper.OrganizerMapper;
import com.eventflow.repository.OrganizerRepository;
import com.eventflow.service.PageSupport;
import com.eventflow.service.interfaces.OrganizerService;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrganizerServiceImpl implements OrganizerService {
    private static final Set<String> SORTABLE = Set.of("id", "name", "email", "organization", "createdAt");

    private final OrganizerRepository repository;
    private final EventRepository events;
    private final OrganizerMapper mapper;

    public OrganizerServiceImpl(OrganizerRepository repository, EventRepository events, OrganizerMapper mapper) {
        this.repository = repository;
        this.events = events;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public OrganizerResponse create(OrganizerRequest request) {
        Organizer entity = new Organizer();
        ensureEmailFree(request.email(), null);
        mapper.apply(request, entity);
        return mapper.toResponse(repository.saveAndFlush(entity), 0);
    }

    @Override
    @Transactional
    public OrganizerResponse update(Long id, OrganizerRequest request) {
        Organizer entity = find(id);
        ensureEmailFree(request.email(), id);
        mapper.apply(request, entity);
        return toResponses(List.of(repository.saveAndFlush(entity))).get(0);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Organizer entity = find(id);
        if (events.existsByOrganizerId(id)) {
            throw new BusinessRuleViolationException("This organizer still has events and cannot be deleted");
        }
        repository.delete(entity);
    }

    @Override
    public OrganizerResponse getById(Long id) {
        return toResponses(List.of(find(id))).get(0);
    }

    @Override
    public List<OrganizerResponse> getAll() {
        return toResponses(repository.findAll(Sort.by("name", "id")));
    }

    @Override
    public PageResponse<OrganizerResponse> getPage(int page, int size, String sortBy, String sortDirection, String keyword) {
        var pageable = PageSupport.pageable(page, size, sortBy, sortDirection, SORTABLE);
        return PageResponse.of(repository.search(PageSupport.likePattern(keyword), pageable), this::toResponses);
    }

    @Override
    public OrganizerResponse getByEmail(String email) {
        return repository.findByEmailIgnoreCase(email.trim())
                .map(o -> toResponses(List.of(o)).get(0))
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with email " + email));
    }

    private void ensureEmailFree(String email, Long ownId) {
        repository.findByEmailIgnoreCase(email.trim())
                .filter(o -> !o.getId().equals(ownId))
                .ifPresent(o -> {
                    throw new DuplicateResourceException("An organizer with this email already exists");
                });
    }

    private List<OrganizerResponse> toResponses(List<Organizer> items) {
        if (items.isEmpty()) return List.of();
        Map<Long, Long> counts = PageSupport.toMap(events.countByOrganizerIds(items.stream().map(Organizer::getId).toList()));
        return items.stream().map(i -> mapper.toResponse(i, counts.getOrDefault(i.getId(), 0L))).toList();
    }

    private Organizer find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id " + id));
    }
}
