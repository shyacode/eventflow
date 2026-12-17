package com.eventflow.dto.response;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages,
                              boolean first, boolean last) {

    public static <E, T> PageResponse<T> of(Page<E> source, Function<List<E>, List<T>> mapper) {
        return new PageResponse<>(mapper.apply(source.getContent()), source.getNumber(), source.getSize(),
                source.getTotalElements(), source.getTotalPages(), source.isFirst(), source.isLast());
    }
}
