package com.eventflow.service.implementations;

import com.eventflow.dto.request.VenueRequest;
import com.eventflow.dto.response.PageResponse;
import com.eventflow.dto.response.VenueResponse;
import com.eventflow.entity.Venue;
import com.eventflow.exception.BusinessRuleViolationException;
import com.eventflow.exception.ResourceNotFoundException;
import com.eventflow.repository.EventRepository;
import com.eventflow.mapper.VenueMapper;
import com.eventflow.repository.VenueRepository;
import com.eventflow.service.PageSupport;
import com.eventflow.service.interfaces.VenueService;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VenueServiceImpl implements VenueService {
    private static final Set<String> SORTABLE = Set.of("id", "name", "location", "capacity", "createdAt");

    private final VenueRepository repository;
    private final EventRepository events;
    private final VenueMapper mapper;

    public VenueServiceImpl(VenueRepository repository, EventRepository events, VenueMapper mapper) {
        this.repository = repository;
        this.events = events;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public VenueResponse create(VenueRequest request) {
        Venue entity = new Venue();

        mapper.apply(request, entity);
        return mapper.toResponse(repository.saveAndFlush(entity), 0);
    }

    @Override
    @Transactional
    public VenueResponse update(Long id, VenueRequest request) {
        Venue entity = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id " + id));
        int largestLimit = events.maxRegistrationLimitForVenue(id);
        if (request.capacity() < largestLimit) {
            throw new BusinessRuleViolationException("Capacity cannot be lower than " + largestLimit
                    + ", the registration limit of an event at this venue");
        }
        mapper.apply(request, entity);
        return toResponses(List.of(repository.saveAndFlush(entity))).get(0);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Venue entity = find(id);
        if (events.existsByVenueId(id)) {
            throw new BusinessRuleViolationException("This venue still has events and cannot be deleted");
        }
        repository.delete(entity);
    }

    @Override
    public VenueResponse getById(Long id) {
        return toResponses(List.of(find(id))).get(0);
    }

    @Override
    public List<VenueResponse> getAll() {
        return toResponses(repository.findAll(Sort.by("name", "id")));
    }

    @Override
    public PageResponse<VenueResponse> getPage(int page, int size, String sortBy, String sortDirection, String keyword) {
        var pageable = PageSupport.pageable(page, size, sortBy, sortDirection, SORTABLE);
        return PageResponse.of(repository.search(PageSupport.likePattern(keyword), pageable), this::toResponses);
    }

    @Override
    public List<VenueResponse> getByLocation(String location) {
        return toResponses(repository.findByLocationContainingIgnoreCaseOrderByName(location.trim()));
    }

    private List<VenueResponse> toResponses(List<Venue> items) {
        if (items.isEmpty()) return List.of();
        Map<Long, Long> counts = PageSupport.toMap(events.countByVenueIds(items.stream().map(Venue::getId).toList()));
        return items.stream().map(i -> mapper.toResponse(i, counts.getOrDefault(i.getId(), 0L))).toList();
    }

    private Venue find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id " + id));
    }
}
