package com.eventflow.service;

import com.eventflow.exception.InvalidRequestException;
import com.eventflow.repository.IdCount;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Shared helpers for paging, sorting and searching. */
public final class PageSupport {
    private static final int MAX_SIZE = 100;

    private PageSupport() {
    }

    public static Sort sort(String sortBy, String direction, Set<String> allowed) {
        if (!allowed.contains(sortBy)) {
            throw new InvalidRequestException("sortBy must be one of " + allowed.stream().sorted().toList());
        }
        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
            throw new InvalidRequestException("sortDirection must be 'asc' or 'desc'");
        }
        Sort.Direction dir = Sort.Direction.fromString(direction);
        return Sort.by(dir, sortBy).and(Sort.by(dir, "id"));
    }

    public static Pageable pageable(int page, int size, String sortBy, String direction, Set<String> allowed) {
        if (page < 0 || size < 1 || size > MAX_SIZE) {
            throw new InvalidRequestException("page must be 0 or more and size between 1 and " + MAX_SIZE);
        }
        return PageRequest.of(page, size, sort(sortBy, direction, allowed));
    }

    /** Lower-cased LIKE pattern with wildcards escaped by '!'. */
    public static String likePattern(String keyword) {
        String value = keyword == null ? "" : keyword.trim().toLowerCase();
        return "%" + value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    public static Map<Long, Long> toMap(List<IdCount> counts) {
        return counts.stream().collect(Collectors.toMap(IdCount::getId, IdCount::getTotal));
    }
}
